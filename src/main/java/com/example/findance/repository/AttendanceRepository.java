package com.example.findance.repository;

import com.example.findance.model.Attendance;
import com.example.findance.model.SectionKey;
import com.example.findance.model.Student;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findBySectionKey(SectionKey sectionKey);

    List<Attendance> findByStudent(Student student);

    Optional<Attendance> findBySectionKeyAndStudent(SectionKey sectionKey, Student student);

    void deleteBySectionKey(SectionKey newKey);

    @Transactional
    @Modifying
    @Query("DELETE FROM Attendance a WHERE a.sectionKey = :sectionKey AND LOWER(a.student.studentName) IN :studentNames")
    void deleteBySectionKeyAndStudentNames(@Param("sectionKey") SectionKey sectionKey,
                                           @Param("studentNames") Set<String> studentNames);

}
