package com.example.findance.repository;

import com.example.findance.model.StudentFee;
import com.example.findance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    Optional<StudentFee> findByStudentAndYearAndMonth(Student student, int year, int month);
    List<StudentFee> findByYearAndMonth(int year, int month);
    List<StudentFee> findByStudent(Student student);
}
