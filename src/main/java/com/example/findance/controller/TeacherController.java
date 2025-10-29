package com.example.findance.controller;

import com.example.findance.model.Teacher;
import com.example.findance.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    // 🔹 Create Teacher
    @PostMapping("/create")
    public ResponseEntity<String> createTeacher(@RequestBody Teacher teacher) {
        return teacherService.createTeacher(teacher);
    }

    // 🔹 Get all Teachers
    @GetMapping("/all")
    public ResponseEntity<List<Teacher>> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    // 🔹 Get Teacher by Name
    @GetMapping("/get/{teacherName}")
    public ResponseEntity<Teacher> getTeacherByName(@PathVariable String teacherName) {
        return teacherService.getTeacherByName(teacherName);
    }

    // 🔹 Update Teacher
    @PutMapping("/update/{teacherName}")
    public ResponseEntity<String> updateTeacher(
            @PathVariable String teacherName,
            @RequestBody Teacher updatedTeacher) {
        return teacherService.updateTeacher(teacherName, updatedTeacher);
    }

    // 🔹 Delete Teacher (JSON body instead of path variable)
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteTeacher(@RequestBody Map<String, String> request) {
        String teacherName = request.get("teacherName");
        return teacherService.deleteTeacher(teacherName);
    }
}
