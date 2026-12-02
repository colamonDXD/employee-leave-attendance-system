package com.leaveattendance.dto;

import com.leaveattendance.entity.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeaveStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private LeaveStatus status;

    @Size(max = 255, message = "Remarks must be at most 255 characters")
    private String remarks;

    @Size(max = 50, message = "Approved by must be at most 50 characters")
    private String approvedBy;
}
