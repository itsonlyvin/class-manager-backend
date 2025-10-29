package com.example.findance.repository;

import com.example.findance.model.Attendance;
import com.example.findance.model.SectionKey;
import com.example.findance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findBySectionKey(SectionKey sectionKey);

    List<Attendance> findByStudent(Student student);

    Optional<Attendance> findBySectionKeyAndStudent(SectionKey sectionKey, Student student);
}
