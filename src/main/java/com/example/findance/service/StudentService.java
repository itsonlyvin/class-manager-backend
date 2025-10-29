package com.example.findance.service;

import com.example.findance.model.Student;
import org.springframework.http.ResponseEntity;

public interface StudentService {
    ResponseEntity<String> createStudent(Student student);
    ResponseEntity<String> updateStudent(String studentName, Student updatedStudent);
    ResponseEntity<String> deleteStudent(String studentName);
    ResponseEntity<Object> getStudentByName(String studentName);
    ResponseEntity<Object> getAllStudents();
}
