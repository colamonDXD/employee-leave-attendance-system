package com.leaveattendance.repository;

import com.leaveattendance.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {
    boolean existsByLeaveTypeCodeIgnoreCase(String leaveTypeCode);
}
