package com.leaveattendance.service;

import com.leaveattendance.dto.EmployeeRequest;
import com.leaveattendance.entity.Department;
import com.leaveattendance.entity.Employee;
import com.leaveattendance.exception.BusinessRuleException;
import com.leaveattendance.exception.ResourceNotFoundException;
import com.leaveattendance.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;

    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        return employeeRepository.findAllWithDepartment();
    }

    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        return employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Employee> findByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentIdWithDepartment(departmentId);
    }

    public Employee create(EmployeeRequest request) {
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(request.getEmployeeCode())) {
            throw new BusinessRuleException("An employee with code '" + request.getEmployeeCode() + "' already exists");
        }
        if (employeeRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new BusinessRuleException("An employee with email '" + request.getEmail() + "' already exists");
        }
        Department department = departmentService.findById(request.getDepartmentId());

        Employee employee = new Employee();
        applyRequest(employee, request, department);
        return employeeRepository.save(employee);
    }

    public Employee update(Long id, EmployeeRequest request) {
        Employee existing = findById(id);

        if (!existing.getEmployeeCode().equalsIgnoreCase(request.getEmployeeCode())
                && employeeRepository.existsByEmployeeCodeIgnoreCase(request.getEmployeeCode())) {
            throw new BusinessRuleException("An employee with code '" + request.getEmployeeCode() + "' already exists");
        }
        if (!existing.getEmail().equalsIgnoreCase(request.getEmail())
                && employeeRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new BusinessRuleException("An employee with email '" + request.getEmail() + "' already exists");
        }
        Department department = departmentService.findById(request.getDepartmentId());
        applyRequest(existing, request, department);
        return employeeRepository.save(existing);
    }

    private void applyRequest(Employee employee, EmployeeRequest request, Department department) {
        employee.setEmployeeCode(request.getEmployeeCode());
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setDesignation(request.getDesignation());
        employee.setDateOfJoining(request.getDateOfJoining());
        employee.setDepartment(department);
        employee.setActive(request.getActive() == null || request.getActive());
    }

    /**
     * Soft delete: deactivate rather than hard-delete, because historical leave and attendance
     * records reference this employee and must remain intact for reporting.
     */
    public void deactivate(Long id) {
        Employee existing = findById(id);
        existing.setActive(false);
        employeeRepository.save(existing);
    }

    public void delete(Long id) {
        Employee existing = findById(id);
        if (!existing.getLeaveRequests().isEmpty() || !existing.getAttendances().isEmpty()) {
            throw new BusinessRuleException("Cannot permanently delete employee '" + existing.getEmployeeCode()
                    + "' because leave or attendance history exists. Deactivate instead.");
        }
        employeeRepository.delete(existing);
    }
}
