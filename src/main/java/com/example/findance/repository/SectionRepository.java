package com.example.findance.repository;

import com.example.findance.model.Section;
import com.example.findance.model.SectionKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SectionRepository extends JpaRepository<Section, SectionKey> {
    Optional<Section> findById(SectionKey id);
}
