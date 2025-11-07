package com.example.findance.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attendance")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Embedded section key (no separate sectionId)
    @Embedded
    private SectionKey sectionKey;

    @ManyToOne
    @JoinColumn(name = "student_name", referencedColumnName = "studentName")
    private Student student;

    private boolean present;


}
