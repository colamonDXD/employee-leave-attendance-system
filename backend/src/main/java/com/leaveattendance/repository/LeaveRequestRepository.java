package com.leaveattendance.repository;

import com.leaveattendance.entity.LeaveRequest;
import com.leaveattendance.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    /**
     * Fetch-joins employee and leaveType so DTO mapping done in the controller (outside the
     * @Transactional service method) never triggers a LazyInitializationException.
     */
    @Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee JOIN FETCH lr.leaveType")
    List<LeaveRequest> findAllWithDetails();

    @Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee JOIN FETCH lr.leaveType WHERE lr.employee.employeeId = :employeeId")
    List<LeaveRequest> findByEmployeeIdWithDetails(@Param("employeeId") Long employeeId);

    @Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee JOIN FETCH lr.leaveType WHERE lr.status = :status")
    List<LeaveRequest> findByStatusWithDetails(@Param("status") LeaveStatus status);

    @Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee JOIN FETCH lr.leaveType WHERE lr.leaveRequestId = :id")
    Optional<LeaveRequest> findByIdWithDetails(@Param("id") Long id);

    /**
     * Finds leave requests for the same employee that overlap the given date range,
     * excluding cancelled/rejected ones and (on update) the record itself. Used to
     * reject overlapping leave applications.
     */
    @Query("""
            SELECT lr FROM LeaveRequest lr
            WHERE lr.employee.employeeId = :employeeId
              AND lr.status IN ('PENDING', 'APPROVED')
              AND (:excludeId IS NULL OR lr.leaveRequestId <> :excludeId)
              AND lr.startDate <= :endDate
              AND lr.endDate >= :startDate
            """)
    List<LeaveRequest> findOverlapping(@Param("employeeId") Long employeeId,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate,
                                        @Param("excludeId") Long excludeId);

    @Query("""
            SELECT COALESCE(SUM(lr.numberOfDays), 0) FROM LeaveRequest lr
            WHERE lr.employee.employeeId = :employeeId
              AND lr.leaveType.leaveTypeId = :leaveTypeId
              AND lr.status = 'APPROVED'
              AND YEAR(lr.startDate) = :year
            """)
    Integer sumApprovedDaysForEmployeeAndTypeInYear(@Param("employeeId") Long employeeId,
                                                      @Param("leaveTypeId") Long leaveTypeId,
                                                      @Param("year") int year);
}
