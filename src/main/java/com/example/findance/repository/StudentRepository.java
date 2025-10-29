package com.example.findance.repository;

import com.example.findance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, String> {

    // Case-insensitive search by student name
    @Query("SELECT s FROM Student s WHERE LOWER(s.studentName) = LOWER(:studentName)")
    Student findByStudentNameIgnoreCase(@Param("studentName") String studentName);
}
