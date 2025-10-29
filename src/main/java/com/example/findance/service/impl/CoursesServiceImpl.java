package com.example.findance.service.impl;

import com.example.findance.model.Courses;
import com.example.findance.repository.CoursesRepository;
import com.example.findance.service.CoursesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CoursesServiceImpl implements CoursesService {

    @Autowired
    private CoursesRepository coursesRepository;

    @Override
    public ResponseEntity<String> createCourse(Courses course) {
        try {
            // Validate name
            if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Course name cannot be empty.");
            }

            String normalizedName = course.getCourseName().trim().toLowerCase();

            if (coursesRepository.existsById(normalizedName)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Course already exists.");
            }

            course.setCourseName(normalizedName);
            coursesRepository.save(course);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Course created successfully: " + normalizedName);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating course: " + e.getMessage());
        }
    }


    @Override
    public ResponseEntity<List<Courses>> getAllCourses() {
        try {
            List<Courses> courses = coursesRepository.findAll();
            if (courses.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity<Courses> getCourseByName(String courseName) {
        try {
            String normalizedName = courseName.toLowerCase();
            Optional<Courses> course = coursesRepository.findById(normalizedName);
            return course.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Override
    public ResponseEntity<String> updateCourse(String courseName, Courses updatedCourse) {
        try {
            // ✅ Validate old name
            if (courseName == null || courseName.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Course name cannot be null or empty.");
            }

            String normalizedOldName = courseName.trim().toLowerCase();
            Optional<Courses> existingCourseOpt = coursesRepository.findById(normalizedOldName);

            if (existingCourseOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Course not found: " + courseName);
            }

            Courses existingCourse = existingCourseOpt.get();

            // ✅ Validate new name
            if (updatedCourse.getCourseName() == null || updatedCourse.getCourseName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Updated course name cannot be empty.");
            }

            String normalizedNewName = updatedCourse.getCourseName().trim().toLowerCase();

            // ✅ Handle name change safely
            if (!normalizedNewName.equals(normalizedOldName)) {
                if (coursesRepository.existsById(normalizedNewName)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body("A course with the new name already exists.");
                }

                coursesRepository.deleteById(normalizedOldName);
                existingCourse.setCourseName(normalizedNewName);
            }

            // ✅ Validate rate per hour (optional)
            if (updatedCourse.getRatePerHour() == null || updatedCourse.getRatePerHour() < 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Rate per hour must be a non-negative number.");
            }

            // ✅ Update rate
            existingCourse.setRatePerHour(updatedCourse.getRatePerHour());

            coursesRepository.save(existingCourse);
            return ResponseEntity.ok("Course updated successfully: " + normalizedNewName);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating course: " + e.getMessage());
        }
    }



    @Override
    public ResponseEntity<String> deleteCourse(String courseName) {
        try {
            String normalizedName = courseName.toLowerCase();
            if (!coursesRepository.existsById(normalizedName)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Course not found.");
            }

            coursesRepository.deleteById(normalizedName);
            return ResponseEntity.ok("Course deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting course: " + e.getMessage());
        }
    }
}
