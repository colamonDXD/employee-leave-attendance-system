package com.leaveattendance.controller;

import com.leaveattendance.dto.AttendanceRequest;
import com.leaveattendance.dto.AttendanceResponse;
import com.leaveattendance.entity.Attendance;
import com.leaveattendance.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping
    public List<AttendanceResponse> getAll(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        List<Attendance> results;
        if (employeeId != null && from != null && to != null) {
            results = attendanceService.findByEmployeeAndRange(employeeId, from, to);
        } else if (employeeId != null) {
            results = attendanceService.findByEmployee(employeeId);
        } else if (date != null) {
            results = attendanceService.findByDate(date);
        } else if (from != null && to != null) {
            results = attendanceService.findByRange(from, to);
        } else {
            results = attendanceService.findAll();
        }
        return results.stream().map(AttendanceResponse::from).toList();
    }

    @GetMapping("/{id}")
    public AttendanceResponse getById(@PathVariable Long id) {
        return AttendanceResponse.from(attendanceService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse create(@Valid @RequestBody AttendanceRequest request) {
        return AttendanceResponse.from(attendanceService.create(request));
    }

    @PutMapping("/{id}")
    public AttendanceResponse update(@PathVariable Long id, @Valid @RequestBody AttendanceRequest request) {
        return AttendanceResponse.from(attendanceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        attendanceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
