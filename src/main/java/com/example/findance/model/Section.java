package com.example.findance.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "class_section")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Section {

    @EmbeddedId
    private SectionKey id;

    private boolean repeatWeekly;

    private Integer repeatCount;

    private String adminRemark;

}
