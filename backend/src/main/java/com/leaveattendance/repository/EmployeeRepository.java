package com.leaveattendance.repository;

import com.leaveattendance.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);
    boolean existsByEmailIgnoreCase(String email);
    List<Employee> findByDepartment_DepartmentId(Long departmentId);

    /**
     * Fetch-joins department so the DTO mapping done in the controller (outside the
     * @Transactional service method) never triggers a LazyInitializationException.
     */
    @Query("SELECT e FROM Employee e JOIN FETCH e.department")
    List<Employee> findAllWithDepartment();

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.department.departmentId = :departmentId")
    List<Employee> findByDepartmentIdWithDepartment(@Param("departmentId") Long departmentId);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.employeeId = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);
}
