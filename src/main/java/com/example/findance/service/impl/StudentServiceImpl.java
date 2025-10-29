package com.example.findance.service.impl;

import com.example.findance.model.Student;
import com.example.findance.repository.CoursesRepository;
import com.example.findance.repository.StudentRepository;
import com.example.findance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CoursesRepository coursesRepository;

    /// 🔹 Create Student (always save in lowercase)
    @Override
    public ResponseEntity<String> createStudent(Student student) {
        try {
            // Validate student name
            if (student.getStudentName() == null || student.getStudentName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Student name cannot be empty.");
            }

            String normalizedName = student.getStudentName().trim().toLowerCase();

            if (studentRepository.findByStudentNameIgnoreCase(normalizedName) != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Student already exists with name: " + student.getStudentName());
            }

            // Validate phone and email
            if (student.getPhoneNumber() == null || student.getPhoneNumber().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Phone number cannot be empty.");
            }

            if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Email cannot be empty.");
            }

            // Validate courses
            if (student.getCoursesPre() != null && !student.getCoursesPre().isEmpty()) {
                for (String courseName : student.getCoursesPre()) {
                    String normalizedCourse = courseName.trim().toLowerCase();
                    if (!coursesRepository.existsById(normalizedCourse)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body("Invalid course: " + courseName + ". It does not exist in the courses list.");
                    }
                }
            }

            student.setStudentName(normalizedName);
            studentRepository.save(student);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Student created successfully: " + normalizedName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating student: " + e.getMessage());
        }
    }


    /// 🔹 Update Student (case-insensitive + validate courses)
    @Override
    public ResponseEntity<String> updateStudent(String studentName, Student updatedStudent) {
        try {
            // ✅ Validate input name
            if (studentName == null || studentName.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Student name cannot be null or empty.");
            }

            String normalizedOldName = studentName.trim().toLowerCase();
            Student existingStudent = studentRepository.findByStudentNameIgnoreCase(normalizedOldName);

            if (existingStudent == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Student not found: " + studentName);
            }

            // ✅ Validate updated name
            if (updatedStudent.getStudentName() != null) {
                if (updatedStudent.getStudentName().trim().isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Updated student name cannot be empty.");
                }
            }

            // ✅ Validate phone
            if (updatedStudent.getPhoneNumber() == null || updatedStudent.getPhoneNumber().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Phone number cannot be empty.");
            }

            // ✅ Validate email
            if (updatedStudent.getEmail() == null || updatedStudent.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Email cannot be empty.");
            }

            // ✅ Validate course list
            if (updatedStudent.getCoursesPre() != null && !updatedStudent.getCoursesPre().isEmpty()) {
                for (String courseName : updatedStudent.getCoursesPre()) {
                    if (courseName == null || courseName.trim().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body("Course name in list cannot be empty.");
                    }
                    String normalizedCourse = courseName.trim().toLowerCase();
                    if (!coursesRepository.existsById(normalizedCourse)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body("Invalid course: " + courseName + ". It does not exist in the courses list.");
                    }
                }
            }

            // ✅ Handle name change
            String normalizedNewName = updatedStudent.getStudentName() != null
                    ? updatedStudent.getStudentName().trim().toLowerCase()
                    : normalizedOldName;

            if (!normalizedNewName.equals(normalizedOldName)) {
                if (studentRepository.findByStudentNameIgnoreCase(normalizedNewName) != null) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body("A student already exists with the name: " + updatedStudent.getStudentName());
                }

                studentRepository.delete(existingStudent);
                existingStudent.setStudentName(normalizedNewName);
            }

            // ✅ Update other fields
            existingStudent.setPhoneNumber(updatedStudent.getPhoneNumber().trim());
            existingStudent.setEmail(updatedStudent.getEmail().trim());
            existingStudent.setAge(updatedStudent.getAge());
            existingStudent.setCoursesPre(updatedStudent.getCoursesPre());

            studentRepository.save(existingStudent);

            return ResponseEntity.ok("Student updated successfully: " + normalizedNewName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating student: " + e.getMessage());
        }
    }




    /// 🔹 Delete Student (case-insensitive search)
    @Override
    public ResponseEntity<String> deleteStudent(String studentName) {
        try {
            String normalizedName = studentName.toLowerCase();
            Student existingStudent = studentRepository.findByStudentNameIgnoreCase(normalizedName);

            if (existingStudent == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Student not found: " + studentName);
            }

            studentRepository.delete(existingStudent);
            return ResponseEntity.ok("Student deleted successfully: " + normalizedName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting student: " + e.getMessage());
        }
    }

    /// 🔹 Get Student By Name (case-insensitive)
    @Override
    public ResponseEntity<Object> getStudentByName(String studentName) {
        try {
            String normalizedName = studentName.toLowerCase();
            Student student = studentRepository.findByStudentNameIgnoreCase(normalizedName);

            if (student == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Student not found: " + studentName);
            }

            return ResponseEntity.ok(student);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching student: " + e.getMessage());
        }
    }

    /// 🔹 Get All Students
    @Override
    public ResponseEntity<Object> getAllStudents() {
        try {
            List<Student> students = studentRepository.findAll();
            if (students.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("No students available.");
            }
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching students: " + e.getMessage());
        }
    }
}
