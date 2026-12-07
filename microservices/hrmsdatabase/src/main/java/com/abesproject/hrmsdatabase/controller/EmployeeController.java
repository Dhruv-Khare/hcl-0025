package com.abesproject.hrmsdatabase.controller;

import com.abesproject.hrmsdatabase.model.Employee;
import com.abesproject.hrmsdatabase.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5173/", "${FRONTEND_URL:http://localhost:5173}"}) // Enables React app on port 5173 or FRONTEND_URL to access this API
@RequestMapping("/v1/user")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/")
    public String msg() {
        return "HRMS Backend is running!";
    }

    @PostMapping("/addemp")
    public String addnewEmployee(@RequestBody Employee employee) {
        return employeeService.createNewEmployee(employee);
    }

    @GetMapping("/getall")
    public List<Employee> getallEmployee() {
        return employeeService.getAllEmployee();
    }

    @GetMapping("/getbyid/{empid}")
    public Optional<Employee> getbyId(@PathVariable Long empid) {
        return employeeService.getById(empid);
    }

    @DeleteMapping("/deletebyid/{empid}")
    public String deleteById(@PathVariable Long empid) {
        return employeeService.deletebyid(empid);
    }

    @DeleteMapping("/deleteall")
    public String deleteall() {
        return employeeService.deleteall();
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam long empid, @RequestParam String password) {
        Optional<Employee> authenticated = employeeService.authenticate(empid, password);
        if (authenticated.isPresent()) {
            Employee emp = authenticated.get();
            String role = (emp.getRole() == null || emp.getRole().isBlank()) ? "EMPLOYEE" : emp.getRole();
            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "emp_id", emp.getEmpid(),
                    "emp_name", emp.getEmp_name() != null ? emp.getEmp_name() : "",
                    "role", role
            ));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid Employee ID or Password"));
    }
}

