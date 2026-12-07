package com.abesproject.hrmsdatabase.controller;

import com.abesproject.hrmsdatabase.dto.MonthlyAttendanceResponse;
import com.abesproject.hrmsdatabase.model.Attendance;
import com.abesproject.hrmsdatabase.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5173/", "${FRONTEND_URL:http://localhost:5173}"})
@RequestMapping("/v1/user/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/markattendance")
    public String markAttendance(@RequestBody Attendance attendance) {
        System.out.println("InTime received: " + attendance.getInTime());
        return attendanceService.markAttendance(attendance);
    }

    @GetMapping("/employee/{empid}")
    public List<Attendance> getAttendanceByEmployee(@PathVariable Long empid) {
        return attendanceService.getAttendanceByEmpId(empid);
    }

    @GetMapping("/getbyemp/{empid}")
    public List<Attendance> getByEmployeeId(@PathVariable Long empid) {
        return attendanceService.getAttendanceByEmpId(empid);
    }

    @GetMapping("/all")
    public List<Attendance> getAllAttendance() {
        return attendanceService.getAllAttendance();
    }

    @GetMapping("/getall")
    public List<Attendance> getAllAttendanceAlias() {
        return attendanceService.getAllAttendance();
    }

    @GetMapping("/getbyid/{id}")
    public Optional<Attendance> getById(@PathVariable Long id) {
        return attendanceService.getById(id);
    }

    @GetMapping("/employee/{empId}/monthly")
    public MonthlyAttendanceResponse getMonthlyAttendance(
            @PathVariable Long empId,
            @RequestParam int month,
            @RequestParam int year) {
        return attendanceService.getMonthlyAttendance(empId, month, year);
    }
}

