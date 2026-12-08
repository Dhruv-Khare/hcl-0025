package com.hcl.unittesting.service;

import com.hcl.unittesting.entity.Student;
import com.hcl.unittesting.repository.StudentRepository;

import java.util.Optional;

public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null");
        }
        Optional<Student> existing = studentRepository.existByEmail(student.getEmail());
        if (existing.isPresent()) {
            throw new IllegalStateException("Student with email already exists: " + student.getEmail());
        }
        return studentRepository.save(student);
    }

    public boolean deleteStudent(Long id) {
        return studentRepository.deleteById(id);
    }
}
