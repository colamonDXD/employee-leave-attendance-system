package com.leaveattendance.controller;

import com.leaveattendance.dto.LeaveRequestRequest;
import com.leaveattendance.dto.LeaveRequestResponse;
import com.leaveattendance.dto.LeaveStatusUpdateRequest;
import com.leaveattendance.entity.LeaveRequest;
import com.leaveattendance.entity.LeaveStatus;
import com.leaveattendance.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @GetMapping
    public List<LeaveRequestResponse> getAll(@RequestParam(required = false) Long employeeId,
                                              @RequestParam(required = false) LeaveStatus status) {
        List<LeaveRequest> results;
        if (employeeId != null) {
            results = leaveRequestService.findByEmployee(employeeId);
        } else if (status != null) {
            results = leaveRequestService.findByStatus(status);
        } else {
            results = leaveRequestService.findAll();
        }
        return results.stream().map(LeaveRequestResponse::from).toList();
    }

    @GetMapping("/{id}")
    public LeaveRequestResponse getById(@PathVariable Long id) {
        return LeaveRequestResponse.from(leaveRequestService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequestResponse create(@Valid @RequestBody LeaveRequestRequest request) {
        return LeaveRequestResponse.from(leaveRequestService.create(request));
    }

    @PutMapping("/{id}")
    public LeaveRequestResponse update(@PathVariable Long id, @Valid @RequestBody LeaveRequestRequest request) {
        return LeaveRequestResponse.from(leaveRequestService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public LeaveRequestResponse updateStatus(@PathVariable Long id, @Valid @RequestBody LeaveStatusUpdateRequest request) {
        return LeaveRequestResponse.from(leaveRequestService.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        leaveRequestService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
