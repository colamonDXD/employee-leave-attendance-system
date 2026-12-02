package com.leaveattendance.service;

import com.leaveattendance.entity.Department;
import com.leaveattendance.exception.BusinessRuleException;
import com.leaveattendance.exception.ResourceNotFoundException;
import com.leaveattendance.repository.DepartmentRepository;
import com.leaveattendance.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Department findById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    public Department create(Department department) {
        if (departmentRepository.existsByDepartmentCodeIgnoreCase(department.getDepartmentCode())) {
            throw new BusinessRuleException("A department with code '" + department.getDepartmentCode() + "' already exists");
        }
        department.setDepartmentId(null);
        if (department.getActive() == null) {
            department.setActive(true);
        }
        return departmentRepository.save(department);
    }

    public Department update(Long id, Department payload) {
        Department existing = findById(id);
        if (!existing.getDepartmentCode().equalsIgnoreCase(payload.getDepartmentCode())
                && departmentRepository.existsByDepartmentCodeIgnoreCase(payload.getDepartmentCode())) {
            throw new BusinessRuleException("A department with code '" + payload.getDepartmentCode() + "' already exists");
        }
        existing.setDepartmentCode(payload.getDepartmentCode());
        existing.setDepartmentName(payload.getDepartmentName());
        existing.setLocation(payload.getLocation());
        if (payload.getActive() != null) {
            existing.setActive(payload.getActive());
        }
        return departmentRepository.save(existing);
    }

    /**
     * Soft delete: deactivate rather than hard-delete, because historical employee/leave/attendance
     * records reference this department and must not be orphaned or silently lost.
     */
    public void deactivate(Long id) {
        Department existing = findById(id);
        existing.setActive(false);
        departmentRepository.save(existing);
    }

    public void delete(Long id) {
        Department existing = findById(id);
        if (!employeeRepository.findByDepartment_DepartmentId(id).isEmpty()) {
            throw new BusinessRuleException("Cannot permanently delete department '" + existing.getDepartmentName()
                    + "' because it still has employees assigned. Deactivate it instead.");
        }
        departmentRepository.delete(existing);
    }
}
