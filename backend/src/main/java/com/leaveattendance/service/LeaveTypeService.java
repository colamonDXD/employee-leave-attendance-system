package com.leaveattendance.service;

import com.leaveattendance.entity.LeaveType;
import com.leaveattendance.exception.BusinessRuleException;
import com.leaveattendance.exception.ResourceNotFoundException;
import com.leaveattendance.repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;

    @Transactional(readOnly = true)
    public List<LeaveType> findAll() {
        return leaveTypeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public LeaveType findById(Long id) {
        return leaveTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found with id: " + id));
    }

    public LeaveType create(LeaveType leaveType) {
        if (leaveTypeRepository.existsByLeaveTypeCodeIgnoreCase(leaveType.getLeaveTypeCode())) {
            throw new BusinessRuleException("A leave type with code '" + leaveType.getLeaveTypeCode() + "' already exists");
        }
        leaveType.setLeaveTypeId(null);
        if (leaveType.getActive() == null) {
            leaveType.setActive(true);
        }
        return leaveTypeRepository.save(leaveType);
    }

    public LeaveType update(Long id, LeaveType payload) {
        LeaveType existing = findById(id);
        if (!existing.getLeaveTypeCode().equalsIgnoreCase(payload.getLeaveTypeCode())
                && leaveTypeRepository.existsByLeaveTypeCodeIgnoreCase(payload.getLeaveTypeCode())) {
            throw new BusinessRuleException("A leave type with code '" + payload.getLeaveTypeCode() + "' already exists");
        }
        existing.setLeaveTypeCode(payload.getLeaveTypeCode());
        existing.setLeaveTypeName(payload.getLeaveTypeName());
        existing.setMaxDaysAllowed(payload.getMaxDaysAllowed());
        if (payload.getActive() != null) {
            existing.setActive(payload.getActive());
        }
        return leaveTypeRepository.save(existing);
    }

    public void deactivate(Long id) {
        LeaveType existing = findById(id);
        existing.setActive(false);
        leaveTypeRepository.save(existing);
    }
}
