package com.example.findance.service;

import com.example.findance.model.Teacher;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface TeacherService {

    ResponseEntity<String> createTeacher(Teacher teacher);

    ResponseEntity<List<Teacher>> getAllTeachers();

    ResponseEntity<Teacher> getTeacherByName(String teacherName);

    ResponseEntity<String> updateTeacher(String teacherName, Teacher updatedTeacher);

    ResponseEntity<String> deleteTeacher(String teacherName);
}
