package com.leaveattendance.repository;

import com.leaveattendance.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByDepartmentCodeIgnoreCase(String departmentCode);
    Optional<Department> findByDepartmentCodeIgnoreCase(String departmentCode);
}
