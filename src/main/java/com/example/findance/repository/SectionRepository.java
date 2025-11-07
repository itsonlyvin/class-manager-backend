package com.example.findance.repository;

import com.example.findance.model.Section;
import com.example.findance.model.SectionKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SectionRepository extends JpaRepository<Section, SectionKey> {
    Optional<Section> findById(SectionKey id);

    @Query("SELECT s FROM Section s WHERE LOWER(s.id.teacherName) = LOWER(:teacherName)")
    List<Section> findByTeacherNameIgnoreCase(String teacherName);

    @Query("SELECT s FROM Section s WHERE LOWER(s.id.courseName) = LOWER(:courseName)")
    List<Section> findByCourseNameIgnoreCase(String courseName);



}
