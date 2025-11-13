package com.example.findance.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "student_fees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_name", referencedColumnName = "studentName", nullable = false)
    private Student student;

    private int year;
    private int month;

    private double totalFee;        // computed from attendance × rate
    private double discount;        // optional
    private double penalty;         // optional
    private double finalAmount;     // computed as totalFee - discount + penalty

    private boolean paid;
    private LocalDate paymentDate;
    private String paymentMode;     // e.g. Cash, UPI, Bank
    private String remarks;

    @Column(unique = true)
    private String uniqueKey; // e.g. student_2025_11

    @PrePersist
    @PreUpdate
    public void generateKey() {
        this.uniqueKey = student.getStudentName().toLowerCase() + "_" + year + "_" + month;
    }
}
