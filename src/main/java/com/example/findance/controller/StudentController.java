package com.example.findance.controller;

import com.example.findance.model.Student;
import com.example.findance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    /// 🔹 Create a new student
    @PostMapping("/create")
    public ResponseEntity<String> createStudent(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    /// 🔹 Update an existing student
    @PutMapping("/update/{studentName}")
    public ResponseEntity<String> updateStudent(
            @PathVariable String studentName,
            @RequestBody Student updatedStudent) {
        return studentService.updateStudent(studentName, updatedStudent);
    }


    /// 🔹 Delete a student
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteStudent(@RequestBody Map<String, String> body) {
        String studentName = body.get("studentName");
        return studentService.deleteStudent(studentName);
    }

    /// 🔹 Get a student by name
    @GetMapping("/{studentName}")
    public ResponseEntity<Object> getStudentDetails(@PathVariable String studentName) {
        return studentService.getStudentByName(studentName);
    }

    /// 🔹 Get all students
    @GetMapping("/all")
    public ResponseEntity<Object> getAllStudents() {
        return studentService.getAllStudents();
    }
}
