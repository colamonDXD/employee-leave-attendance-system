package com.leaveattendance.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DashboardSummaryResponse {
    private long totalDepartments;
    private long totalEmployees;
    private long activeEmployees;
    private long pendingLeaveRequests;
    private long approvedLeaveRequestsThisMonth;
    private long todayPresentCount;
    private long todayAbsentCount;
    private long todayOnLeaveCount;
    private long todayHalfDayCount;
    private List<LeaveRequestResponse> recentPendingLeaveRequests;
}
