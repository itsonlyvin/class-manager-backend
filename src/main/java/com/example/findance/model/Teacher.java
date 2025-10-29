package com.example.findance.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Entity
@Table(name = "teacher_list")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Teacher {

    @Id
    private String teacherName;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String email;

    @Column(nullable = true)
    private int age;

    // Store as a separate table for flexibility (same logic as students)
    @ElementCollection
    @CollectionTable(
            name = "teacher_courses",
            joinColumns = @JoinColumn(name = "teacher_name")
    )
    @Column(name = "course_name")
    private List<String> coursesTea;
}
