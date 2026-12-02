package com.leaveattendance.service;

import com.leaveattendance.dto.DashboardSummaryResponse;
import com.leaveattendance.dto.LeaveRequestResponse;
import com.leaveattendance.entity.Attendance;
import com.leaveattendance.entity.AttendanceStatus;
import com.leaveattendance.entity.LeaveRequest;
import com.leaveattendance.entity.LeaveStatus;
import com.leaveattendance.repository.AttendanceRepository;
import com.leaveattendance.repository.DepartmentRepository;
import com.leaveattendance.repository.EmployeeRepository;
import com.leaveattendance.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final AttendanceRepository attendanceRepository;

    public DashboardSummaryResponse getSummary() {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();

        summary.setTotalDepartments(departmentRepository.count());
        List<com.leaveattendance.entity.Employee> allEmployees = employeeRepository.findAll();
        summary.setTotalEmployees(allEmployees.size());
        summary.setActiveEmployees(allEmployees.stream().filter(e -> Boolean.TRUE.equals(e.getActive())).count());

        List<LeaveRequest> pending = leaveRequestRepository.findByStatusWithDetails(LeaveStatus.PENDING);
        summary.setPendingLeaveRequests(pending.size());

        LocalDate today = LocalDate.now();
        long approvedThisMonth = leaveRequestRepository.findByStatusWithDetails(LeaveStatus.APPROVED).stream()
                .filter(lr -> lr.getStartDate().getMonth() == today.getMonth() && lr.getStartDate().getYear() == today.getYear())
                .count();
        summary.setApprovedLeaveRequestsThisMonth(approvedThisMonth);

        List<Attendance> todayAttendance = attendanceRepository.findByAttendanceDateWithEmployee(today);
        summary.setTodayPresentCount(todayAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count());
        summary.setTodayAbsentCount(todayAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
        summary.setTodayOnLeaveCount(todayAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count());
        summary.setTodayHalfDayCount(todayAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY).count());

        summary.setRecentPendingLeaveRequests(pending.stream()
                .sorted(Comparator.comparing(LeaveRequest::getAppliedDate).reversed())
                .limit(10)
                .map(LeaveRequestResponse::from)
                .toList());

        return summary;
    }
}
