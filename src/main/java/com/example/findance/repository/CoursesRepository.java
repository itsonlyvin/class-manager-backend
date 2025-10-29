package com.example.findance.repository;

import com.example.findance.model.Courses;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursesRepository extends JpaRepository<Courses, String> {
}
