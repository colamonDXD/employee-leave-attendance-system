package com.leaveattendance.dto;

import com.leaveattendance.entity.Attendance;
import com.leaveattendance.entity.AttendanceStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AttendanceResponse {
    private Long attendanceId;
    private Long employeeId;
    private String employeeName;
    private String employeeCode;
    private LocalDate attendanceDate;
    private AttendanceStatus status;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private String remarks;

    public static AttendanceResponse from(Attendance a) {
        AttendanceResponse r = new AttendanceResponse();
        r.setAttendanceId(a.getAttendanceId());
        if (a.getEmployee() != null) {
            r.setEmployeeId(a.getEmployee().getEmployeeId());
            r.setEmployeeName(a.getEmployee().getFirstName() + " " + a.getEmployee().getLastName());
            r.setEmployeeCode(a.getEmployee().getEmployeeCode());
        }
        r.setAttendanceDate(a.getAttendanceDate());
        r.setStatus(a.getStatus());
        r.setCheckInTime(a.getCheckInTime());
        r.setCheckOutTime(a.getCheckOutTime());
        r.setRemarks(a.getRemarks());
        return r;
    }
}
