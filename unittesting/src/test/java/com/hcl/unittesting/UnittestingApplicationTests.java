package com.hcl.unittesting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.hcl.unittesting.entity.Student;
import com.hcl.unittesting.repository.StudentRepository;
import com.hcl.unittesting.service.StudentService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class UnittestingApplicationTests {
	
	@Mock
	StudentRepository studentRepository;
	
	@InjectMocks
	StudentService studentService;
	
	
	@Test
	public void testAddStudent() {
		Student student = new Student("2001", "Dhruv", "dhruv@example.com");
		when(studentRepository.existByEmail("dhruv@example.com")).thenReturn(Optional.empty());
		when(studentRepository.save(student)).thenReturn(student);

		Student savedStudent = studentService.addStudent(student);

		assertNotNull(savedStudent);
		assertEquals("2001", savedStudent.getId());
		assertEquals("Dhruv", savedStudent.getName());
		assertEquals("dhruv@example.com", savedStudent.getEmail());
		verify(studentRepository).existByEmail("dhruv@example.com");
		verify(studentRepository).save(student);
	}

	@Test
	void contextLoads() {
	}

}
