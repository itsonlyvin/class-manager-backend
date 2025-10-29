package com.example.findance.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Entity
@Table(name = "student_list")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    private String studentName;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String email;

    @Column(nullable = true)
    private int age;

    // Store as separate table for flexibility
    @ElementCollection
    @CollectionTable(
            name = "student_courses",
            joinColumns = @JoinColumn(name = "student_name")
    )
    @Column(name = "course_name")
    private List<String> coursesPre;
}
