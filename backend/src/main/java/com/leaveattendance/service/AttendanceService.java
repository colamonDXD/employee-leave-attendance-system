package com.leaveattendance.service;

import com.leaveattendance.dto.AttendanceRequest;
import com.leaveattendance.entity.Attendance;
import com.leaveattendance.entity.Employee;
import com.leaveattendance.exception.BusinessRuleException;
import com.leaveattendance.exception.ResourceNotFoundException;
import com.leaveattendance.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    @Transactional(readOnly = true)
    public List<Attendance> findAll() {
        return attendanceRepository.findAllWithEmployee();
    }

    @Transactional(readOnly = true)
    public Attendance findById(Long id) {
        return attendanceRepository.findByIdWithEmployee(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeIdWithEmployee(employeeId);
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDateWithEmployee(date);
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByEmployeeAndRange(Long employeeId, LocalDate from, LocalDate to) {
        return attendanceRepository.findByEmployeeAndDateRange(employeeId, from, to);
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByRange(LocalDate from, LocalDate to) {
        return attendanceRepository.findByDateRange(from, to);
    }

    /** Prevents duplicate attendance for the same employee on the same date. */
    public Attendance create(AttendanceRequest request) {
        Employee employee = employeeService.findById(request.getEmployeeId());
        if (attendanceRepository.existsByEmployee_EmployeeIdAndAttendanceDate(employee.getEmployeeId(), request.getAttendanceDate())) {
            throw new BusinessRuleException("Attendance for employee '" + employee.getEmployeeCode()
                    + "' on " + request.getAttendanceDate() + " is already recorded");
        }
        validateTimes(request);

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        applyRequest(attendance, request);
        return attendanceRepository.save(attendance);
    }

    public Attendance update(Long id, AttendanceRequest request) {
        Attendance existing = findById(id);
        Employee employee = employeeService.findById(request.getEmployeeId());

        boolean employeeOrDateChanged = !existing.getEmployee().getEmployeeId().equals(employee.getEmployeeId())
                || !existing.getAttendanceDate().equals(request.getAttendanceDate());
        if (employeeOrDateChanged
                && attendanceRepository.existsByEmployee_EmployeeIdAndAttendanceDate(employee.getEmployeeId(), request.getAttendanceDate())) {
            throw new BusinessRuleException("Attendance for employee '" + employee.getEmployeeCode()
                    + "' on " + request.getAttendanceDate() + " is already recorded");
        }
        validateTimes(request);

        existing.setEmployee(employee);
        applyRequest(existing, request);
        return attendanceRepository.save(existing);
    }

    private void applyRequest(Attendance attendance, AttendanceRequest request) {
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());
        attendance.setCheckInTime(request.getCheckInTime());
        attendance.setCheckOutTime(request.getCheckOutTime());
        attendance.setRemarks(request.getRemarks());
    }

    private void validateTimes(AttendanceRequest request) {
        if (request.getCheckInTime() != null && request.getCheckOutTime() != null
                && request.getCheckOutTime().isBefore(request.getCheckInTime())) {
            throw new BusinessRuleException("Check-out time cannot be before check-in time");
        }
    }

    public void delete(Long id) {
        Attendance existing = findById(id);
        attendanceRepository.delete(existing);
    }
}
