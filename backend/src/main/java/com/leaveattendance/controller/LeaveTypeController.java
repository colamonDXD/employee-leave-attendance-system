package com.leaveattendance.controller;

import com.leaveattendance.entity.LeaveType;
import com.leaveattendance.service.LeaveTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-types")
@RequiredArgsConstructor
public class LeaveTypeController {

    private final LeaveTypeService leaveTypeService;

    @GetMapping
    public List<LeaveType> getAll() {
        return leaveTypeService.findAll();
    }

    @GetMapping("/{id}")
    public LeaveType getById(@PathVariable Long id) {
        return leaveTypeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveType create(@Valid @RequestBody LeaveType leaveType) {
        return leaveTypeService.create(leaveType);
    }

    @PutMapping("/{id}")
    public LeaveType update(@PathVariable Long id, @Valid @RequestBody LeaveType leaveType) {
        return leaveTypeService.update(id, leaveType);
    }

    @PatchMapping("/{id}/deactivate")
    public LeaveType deactivate(@PathVariable Long id) {
        leaveTypeService.deactivate(id);
        return leaveTypeService.findById(id);
    }
}
