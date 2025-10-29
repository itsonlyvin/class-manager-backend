package com.example.findance.controller;

import com.example.findance.model.Courses;
import com.example.findance.service.CoursesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CoursesController {

    @Autowired
    private CoursesService coursesService;

    @PostMapping("/create")
    public ResponseEntity<String> createCourse(@RequestBody Courses course) {
        return coursesService.createCourse(course);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Courses>> getAllCourses() {
        return coursesService.getAllCourses();
    }

    @GetMapping("/{courseName}")
    public ResponseEntity<Courses> getCourseByName(@PathVariable String courseName) {
        return coursesService.getCourseByName(courseName);
    }

    @PutMapping("/update/{courseName}")
    public ResponseEntity<String> updateCourse(@PathVariable String courseName, @RequestBody Courses updatedCourse) {
        return coursesService.updateCourse(courseName, updatedCourse);
    }

    @DeleteMapping("/delete/{courseName}")
    public ResponseEntity<String> deleteCourse(@PathVariable String courseName) {
        return coursesService.deleteCourse(courseName);
    }
}
