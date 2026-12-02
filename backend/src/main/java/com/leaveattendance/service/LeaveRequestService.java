package com.leaveattendance.service;

import com.leaveattendance.dto.LeaveRequestRequest;
import com.leaveattendance.dto.LeaveStatusUpdateRequest;
import com.leaveattendance.entity.Employee;
import com.leaveattendance.entity.LeaveRequest;
import com.leaveattendance.entity.LeaveStatus;
import com.leaveattendance.entity.LeaveType;
import com.leaveattendance.exception.BusinessRuleException;
import com.leaveattendance.exception.ResourceNotFoundException;
import com.leaveattendance.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;
    private final LeaveTypeService leaveTypeService;

    @Transactional(readOnly = true)
    public List<LeaveRequest> findAll() {
        return leaveRequestRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public LeaveRequest findById(Long id) {
        return leaveRequestRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> findByEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeIdWithDetails(employeeId);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> findByStatus(LeaveStatus status) {
        return leaveRequestRepository.findByStatusWithDetails(status);
    }

    public LeaveRequest create(LeaveRequestRequest request) {
        Employee employee = employeeService.findById(request.getEmployeeId());
        LeaveType leaveType = leaveTypeService.findById(request.getLeaveTypeId());

        validateDateRange(request.getStartDate(), request.getEndDate());
        rejectOverlap(employee.getEmployeeId(), request.getStartDate(), request.getEndDate(), null);

        int days = countDays(request.getStartDate(), request.getEndDate());
        checkYearlyCap(employee.getEmployeeId(), leaveType, request.getStartDate(), days, null);

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(employee);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStartDate(request.getStartDate());
        leaveRequest.setEndDate(request.getEndDate());
        leaveRequest.setReason(request.getReason());
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequest.setAppliedDate(LocalDate.now());
        leaveRequest.setNumberOfDays(days);
        return leaveRequestRepository.save(leaveRequest);
    }

    /** Editing the request details (dates/reason/type) is only allowed while it is still PENDING. */
    public LeaveRequest update(Long id, LeaveRequestRequest request) {
        LeaveRequest existing = findById(id);
        if (existing.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING leave requests can be edited; this request is " + existing.getStatus());
        }
        Employee employee = employeeService.findById(request.getEmployeeId());
        LeaveType leaveType = leaveTypeService.findById(request.getLeaveTypeId());

        validateDateRange(request.getStartDate(), request.getEndDate());
        rejectOverlap(employee.getEmployeeId(), request.getStartDate(), request.getEndDate(), id);

        int days = countDays(request.getStartDate(), request.getEndDate());
        checkYearlyCap(employee.getEmployeeId(), leaveType, request.getStartDate(), days, id);

        existing.setEmployee(employee);
        existing.setLeaveType(leaveType);
        existing.setStartDate(request.getStartDate());
        existing.setEndDate(request.getEndDate());
        existing.setReason(request.getReason());
        existing.setNumberOfDays(days);
        return leaveRequestRepository.save(existing);
    }

    private static final Set<LeaveStatus> TERMINAL = EnumSet.of(LeaveStatus.REJECTED, LeaveStatus.CANCELLED);

    /** Allowed transitions: PENDING -> APPROVED/REJECTED/CANCELLED, APPROVED -> CANCELLED. */
    public LeaveRequest updateStatus(Long id, LeaveStatusUpdateRequest request) {
        LeaveRequest existing = findById(id);
        LeaveStatus current = existing.getStatus();
        LeaveStatus target = request.getStatus();

        boolean allowed = switch (current) {
            case PENDING -> target == LeaveStatus.APPROVED || target == LeaveStatus.REJECTED || target == LeaveStatus.CANCELLED;
            case APPROVED -> target == LeaveStatus.CANCELLED;
            case REJECTED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new BusinessRuleException("Cannot change leave request status from " + current + " to " + target);
        }

        if (target == LeaveStatus.APPROVED) {
            checkYearlyCap(existing.getEmployee().getEmployeeId(), existing.getLeaveType(),
                    existing.getStartDate(), existing.getNumberOfDays(), existing.getLeaveRequestId());
        }

        existing.setStatus(target);
        existing.setRemarks(request.getRemarks());
        if (request.getApprovedBy() != null && !request.getApprovedBy().isBlank()) {
            existing.setApprovedBy(request.getApprovedBy());
        }
        return leaveRequestRepository.save(existing);
    }

    /** Deleting is only allowed for requests that never became an approved/rejected part of history. */
    public void delete(Long id) {
        LeaveRequest existing = findById(id);
        if (existing.getStatus() == LeaveStatus.APPROVED || existing.getStatus() == LeaveStatus.REJECTED) {
            throw new BusinessRuleException("Cannot delete a leave request that is " + existing.getStatus()
                    + "; it is part of attendance history. Cancel it instead if it must be withdrawn.");
        }
        leaveRequestRepository.delete(existing);
    }

    private void validateDateRange(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new BusinessRuleException("End date cannot be before start date");
        }
    }

    private void rejectOverlap(Long employeeId, LocalDate start, LocalDate end, Long excludeId) {
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlapping(employeeId, start, end, excludeId);
        if (!overlapping.isEmpty()) {
            throw new BusinessRuleException("This employee already has a pending or approved leave request overlapping "
                    + start + " to " + end);
        }
    }

    private void checkYearlyCap(Long employeeId, LeaveType leaveType, LocalDate start, int incomingDays, Long excludeId) {
        int year = start.getYear();
        int alreadyApproved = leaveRequestRepository.sumApprovedDaysForEmployeeAndTypeInYear(employeeId, leaveType.getLeaveTypeId(), year);
        if (alreadyApproved + incomingDays > leaveType.getMaxDaysAllowed()) {
            throw new BusinessRuleException("Approving/requesting this leave would exceed the " + leaveType.getMaxDaysAllowed()
                    + " day yearly limit for " + leaveType.getLeaveTypeName() + " (already approved: " + alreadyApproved + " day(s))");
        }
    }

    private int countDays(LocalDate start, LocalDate end) {
        return (int) (ChronoUnit.DAYS.between(start, end) + 1);
    }
}
