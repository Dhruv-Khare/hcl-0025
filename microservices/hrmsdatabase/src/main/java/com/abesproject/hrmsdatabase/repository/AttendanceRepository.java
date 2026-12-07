package com.abesproject.hrmsdatabase.repository;

import com.abesproject.hrmsdatabase.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    boolean existsByEmployee_EmpidAndAttendancedate(Long empid, LocalDate attendancedate);
    List<Attendance> findByEmployee_Empid(Long empid);

    @Query("""
            SELECT COUNT(DISTINCT a.attendancedate)
            FROM attendance a
            WHERE a.employee.empid = :empId
            AND a.attendancedate BETWEEN :startDate AND :endDate
            """)
    long countPresentDays(
            @Param("empId") long empId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}