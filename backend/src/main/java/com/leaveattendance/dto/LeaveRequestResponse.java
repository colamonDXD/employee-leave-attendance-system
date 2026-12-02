package com.leaveattendance.dto;

import com.leaveattendance.entity.LeaveRequest;
import com.leaveattendance.entity.LeaveStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class LeaveRequestResponse {
    private Long leaveRequestId;
    private Long employeeId;
    private String employeeName;
    private String employeeCode;
    private Long leaveTypeId;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private LeaveStatus status;
    private LocalDate appliedDate;
    private String remarks;
    private String approvedBy;
    private Integer numberOfDays;

    public static LeaveRequestResponse from(LeaveRequest lr) {
        LeaveRequestResponse r = new LeaveRequestResponse();
        r.setLeaveRequestId(lr.getLeaveRequestId());
        if (lr.getEmployee() != null) {
            r.setEmployeeId(lr.getEmployee().getEmployeeId());
            r.setEmployeeName(lr.getEmployee().getFirstName() + " " + lr.getEmployee().getLastName());
            r.setEmployeeCode(lr.getEmployee().getEmployeeCode());
        }
        if (lr.getLeaveType() != null) {
            r.setLeaveTypeId(lr.getLeaveType().getLeaveTypeId());
            r.setLeaveTypeName(lr.getLeaveType().getLeaveTypeName());
        }
        r.setStartDate(lr.getStartDate());
        r.setEndDate(lr.getEndDate());
        r.setReason(lr.getReason());
        r.setStatus(lr.getStatus());
        r.setAppliedDate(lr.getAppliedDate());
        r.setRemarks(lr.getRemarks());
        r.setApprovedBy(lr.getApprovedBy());
        r.setNumberOfDays(lr.getNumberOfDays());
        return r;
    }
}
