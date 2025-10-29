package com.example.findance.service;

import com.example.findance.model.Courses;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface CoursesService {

    ResponseEntity<String> createCourse(Courses course);

    ResponseEntity<List<Courses>> getAllCourses();

    ResponseEntity<Courses> getCourseByName(String courseName);

    ResponseEntity<String> updateCourse(String courseName, Courses updatedCourse);

    ResponseEntity<String> deleteCourse(String courseName);
}
