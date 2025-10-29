package com.example.findance.service.impl;

import com.example.findance.model.Teacher;
import com.example.findance.repository.CoursesRepository;
import com.example.findance.repository.TeacherRepository;
import com.example.findance.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CoursesRepository coursesRepository;

    // 🔹 Create Teacher
    @Override
    public ResponseEntity<String> createTeacher(Teacher teacher) {
        try {
            // Validate teacher name
            if (teacher.getTeacherName() == null || teacher.getTeacherName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Teacher name cannot be empty.");
            }

            String normalizedName = teacher.getTeacherName().trim().toLowerCase();

            if (teacherRepository.existsById(normalizedName)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Teacher already exists: " + teacher.getTeacherName());
            }

            // Validate phone and email
            if (teacher.getPhoneNumber() == null || teacher.getPhoneNumber().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Phone number cannot be empty.");
            }

            if (teacher.getEmail() == null || teacher.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Email cannot be empty.");
            }

            // Validate courses (if provided)
            if (teacher.getCoursesTea() != null && !teacher.getCoursesTea().isEmpty()) {
                for (String courseName : teacher.getCoursesTea()) {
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

            teacher.setTeacherName(normalizedName);
            teacherRepository.save(teacher);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Teacher created successfully: " + normalizedName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating teacher: " + e.getMessage());
        }
    }

    // 🔹 Get all teachers
    @Override
    public ResponseEntity<List<Teacher>> getAllTeachers() {
        try {
            List<Teacher> teachers = teacherRepository.findAll();
            if (teachers.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }
            return ResponseEntity.ok(teachers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // 🔹 Get teacher by name
    @Override
    public ResponseEntity<Teacher> getTeacherByName(String teacherName) {
        try {
            String normalizedName = teacherName.toLowerCase();
            Optional<Teacher> teacher = teacherRepository.findById(normalizedName);
            return teacher.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // 🔹 Update teacher
    @Override
    public ResponseEntity<String> updateTeacher(String teacherName, Teacher updatedTeacher) {
        try {
            if (teacherName == null || teacherName.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Teacher name cannot be null or empty.");
            }

            String normalizedOldName = teacherName.trim().toLowerCase();
            Optional<Teacher> existingTeacherOpt = teacherRepository.findById(normalizedOldName);

            if (existingTeacherOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Teacher not found: " + teacherName);
            }

            Teacher existingTeacher = existingTeacherOpt.get();

            // Validate phone & email
            if (updatedTeacher.getPhoneNumber() == null || updatedTeacher.getPhoneNumber().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Phone number cannot be empty.");
            }

            if (updatedTeacher.getEmail() == null || updatedTeacher.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Email cannot be empty.");
            }

            // Validate courses
            if (updatedTeacher.getCoursesTea() != null && !updatedTeacher.getCoursesTea().isEmpty()) {
                for (String courseName : updatedTeacher.getCoursesTea()) {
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

            // Handle name change (optional)
            String normalizedNewName = updatedTeacher.getTeacherName() != null
                    ? updatedTeacher.getTeacherName().trim().toLowerCase()
                    : normalizedOldName;

            if (!normalizedNewName.equals(normalizedOldName)) {
                if (teacherRepository.existsById(normalizedNewName)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body("A teacher already exists with the name: " + updatedTeacher.getTeacherName());
                }

                teacherRepository.delete(existingTeacher);
                existingTeacher.setTeacherName(normalizedNewName);
            }

            // Update other fields
            existingTeacher.setPhoneNumber(updatedTeacher.getPhoneNumber().trim());
            existingTeacher.setEmail(updatedTeacher.getEmail().trim());
            existingTeacher.setAge(updatedTeacher.getAge());
            existingTeacher.setCoursesTea(updatedTeacher.getCoursesTea());

            teacherRepository.save(existingTeacher);

            return ResponseEntity.ok("Teacher updated successfully: " + normalizedNewName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating teacher: " + e.getMessage());
        }
    }

    // 🔹 Delete teacher
    @Override
    public ResponseEntity<String> deleteTeacher(String teacherName) {
        try {
            String normalizedName = teacherName.toLowerCase();
            if (!teacherRepository.existsById(normalizedName)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Teacher not found: " + teacherName);
            }

            teacherRepository.deleteById(normalizedName);
            return ResponseEntity.ok("Teacher deleted successfully: " + normalizedName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting teacher: " + e.getMessage());
        }
    }
}
