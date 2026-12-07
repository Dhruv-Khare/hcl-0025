package com.abesproject.hrmsdatabase.service;

import com.abesproject.hrmsdatabase.dto.MonthlyAttendanceResponse;
import com.abesproject.hrmsdatabase.model.Attendance;
import com.abesproject.hrmsdatabase.model.Employee;
import com.abesproject.hrmsdatabase.repository.AttendanceRepository;
import com.abesproject.hrmsdatabase.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public String markAttendance(Attendance attendance) {
        if (attendance.getEmployee() == null || attendance.getEmployee().getEmpid() == null) {
            return "Attendance not marked: Employee information missing";
        }

        Long empId = attendance.getEmployee().getEmpid();

        if (employeeRepository.existsById(empId)) {
            boolean alreadyMarked = attendanceRepository.existsByEmployee_EmpidAndAttendancedate(empId, LocalDate.now());

            if (!alreadyMarked) {
                if (attendance.getAttendancedate() == null) {
                    attendance.setAttendancedate(LocalDate.now());
                }
                if (attendance.getInTime() == null) {
                    attendance.setInTime(LocalDateTime.now());
                }
                attendanceRepository.save(attendance);
                return "Attendance Marked Successfully";
            } else {
                return "Attendance already marked for today";
            }
        } else {
            return "Attendance not marked: Employee does not exist";
        }
    }
    
    public List<Attendance> getAttendanceByEmpId(Long empid) {
        return attendanceRepository.findByEmployee_Empid(empid);
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public Optional<Attendance> getById(Long id) {
        return attendanceRepository.findById(id);
    }

    public MonthlyAttendanceResponse getMonthlyAttendance(long empId, int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Invalid month");
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + empId));

        long presentDays = attendanceRepository.countPresentDays(empId, startDate, endDate);

        return new MonthlyAttendanceResponse(
                employee.getEmpid(),
                employee.getEmp_name(),
                employee.getDesignation(),
                month,
                year,
                Math.toIntExact(presentDays)
        );
    }
}
