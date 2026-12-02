package com.leaveattendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Master entity: a configurable type of leave (e.g. Casual, Sick, Earned) with a yearly cap.
 */
@Entity
@Table(name = "leave_type")
@Getter
@Setter
@NoArgsConstructor
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "leave_type_id")
    private Long leaveTypeId;

    @NotBlank(message = "Leave type code is required")
    @Size(max = 20, message = "Leave type code must be at most 20 characters")
    @Column(name = "leave_type_code", nullable = false, unique = true, length = 20)
    private String leaveTypeCode;

    @NotBlank(message = "Leave type name is required")
    @Size(max = 50, message = "Leave type name must be at most 50 characters")
    @Column(name = "leave_type_name", nullable = false, length = 50)
    private String leaveTypeName;

    @NotNull(message = "Maximum days allowed is required")
    @Min(value = 1, message = "Maximum days allowed must be at least 1")
    @Column(name = "max_days_allowed", nullable = false)
    private Integer maxDaysAllowed;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @JsonIgnore
    @OneToMany(mappedBy = "leaveType", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<LeaveRequest> leaveRequests = new ArrayList<>();
}
