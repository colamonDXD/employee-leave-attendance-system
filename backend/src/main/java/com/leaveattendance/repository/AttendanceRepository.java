package com.leaveattendance.repository;

import com.leaveattendance.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployee_EmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    boolean existsByEmployee_EmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    /**
     * Fetch-joins employee so DTO mapping done in the controller (outside the @Transactional
     * service method) never triggers a LazyInitializationException.
     */
    @Query("SELECT a FROM Attendance a JOIN FETCH a.employee")
    List<Attendance> findAllWithEmployee();

    @Query("SELECT a FROM Attendance a JOIN FETCH a.employee WHERE a.employee.employeeId = :employeeId")
    List<Attendance> findByEmployeeIdWithEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT a FROM Attendance a JOIN FETCH a.employee WHERE a.attendanceId = :id")
    Optional<Attendance> findByIdWithEmployee(@Param("id") Long id);

    @Query("SELECT a FROM Attendance a JOIN FETCH a.employee WHERE a.attendanceDate = :date")
    List<Attendance> findByAttendanceDateWithEmployee(@Param("date") LocalDate date);

    @Query("""
            SELECT a FROM Attendance a JOIN FETCH a.employee
            WHERE a.employee.employeeId = :employeeId
              AND a.attendanceDate BETWEEN :from AND :to
            ORDER BY a.attendanceDate
            """)
    List<Attendance> findByEmployeeAndDateRange(@Param("employeeId") Long employeeId,
                                                 @Param("from") LocalDate from,
                                                 @Param("to") LocalDate to);

    @Query("""
            SELECT a FROM Attendance a JOIN FETCH a.employee
            WHERE a.attendanceDate BETWEEN :from AND :to
            ORDER BY a.attendanceDate, a.employee.employeeId
            """)
    List<Attendance> findByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
