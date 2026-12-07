package com.abesproject.hrmsdatabase;

import com.abesproject.hrmsdatabase.model.Employee;
import com.abesproject.hrmsdatabase.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class HrmsdatabaseApplication {

	public static void main(String[] args) {
		SpringApplication.run(HrmsdatabaseApplication.class, args);
	}

	@Bean
	CommandLineRunner seedDefaultAdmin(EmployeeRepository employeeRepository) {
		return args -> {
			try {
				if (!employeeRepository.existsById(1L)) {
					Employee admin = new Employee(
							1L,
							"System Admin",
							"admin@hrms.com",
							"HR Administrator",
							"Administration",
							"admin123",
							"ADMIN"
					);
					employeeRepository.save(admin);
				}
			} catch (Exception e) {
				System.err.println("Default admin seed skipped: " + e.getMessage());
			}
		};
	}

}
