package com.leaveattendance.dto;

import com.leaveattendance.entity.Employee;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class EmployeeResponse {
    private Long employeeId;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String designation;
    private LocalDate dateOfJoining;
    private Long departmentId;
    private String departmentName;
    private Boolean active;

    public static EmployeeResponse from(Employee e) {
        EmployeeResponse r = new EmployeeResponse();
        r.setEmployeeId(e.getEmployeeId());
        r.setEmployeeCode(e.getEmployeeCode());
        r.setFirstName(e.getFirstName());
        r.setLastName(e.getLastName());
        r.setFullName(e.getFirstName() + " " + e.getLastName());
        r.setEmail(e.getEmail());
        r.setDesignation(e.getDesignation());
        r.setDateOfJoining(e.getDateOfJoining());
        if (e.getDepartment() != null) {
            r.setDepartmentId(e.getDepartment().getDepartmentId());
            r.setDepartmentName(e.getDepartment().getDepartmentName());
        }
        r.setActive(e.getActive());
        return r;
    }
}
