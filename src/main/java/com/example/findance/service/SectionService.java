package com.example.findance.service;

import com.example.findance.model.SectionKey;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SectionService {







    ResponseEntity<String> createSection(String teacherName,
                                         String courseName,
                                         LocalDate date,
                                         LocalTime timeFrom,
                                         LocalTime timeTo,
                                         List<String> studentNames,
                                         boolean repeatWeekly,
                                         Integer repeatCount,
                                         String adminRemark);





    @Transactional
    ResponseEntity<String> updateSection(String teacherName,
                                         String courseName,
                                         LocalDate date,
                                         LocalTime timeFrom,
                                         LocalTime timeTo,
                                         Boolean repeatWeekly,
                                         Integer repeatCount,
                                         String adminRemark,
                                         List<String> oldStudentNames,
                                         List<String> newStudentNames);

    // ---------- Mark Attendance ----------
    ResponseEntity<String> markAttendance(String teacherName,
                                          String courseName,
                                          LocalDate date,
                                          LocalTime timeFrom,
                                          LocalTime timeTo,
                                          String studentName,
                                          boolean present
    );

    // 🔹 Get all sections
    ResponseEntity<Object> getAllSections();

    // 🔹 Get a specific section by identifiers
    ResponseEntity<Object> getSection(String teacherName,
                                      String courseName,
                                      LocalDate date,
                                      LocalTime timeFrom,
                                      LocalTime timeTo);

    // 🔹 Get attendance of a specific section
    ResponseEntity<Object> getAttendanceBySection(String teacherName,
                                                  String courseName,
                                                  LocalDate date,
                                                  LocalTime timeFrom,
                                                  LocalTime timeTo);

    // 🔹 Get attendance of a specific student across sections
    ResponseEntity<Object> getAttendanceByStudent(String studentName);

    // 🔹 Delete a full section
    ResponseEntity<String> deleteSection(String teacherName,
                                         String courseName,
                                         LocalDate date,
                                         LocalTime timeFrom,
                                         LocalTime timeTo);

    // 🔹 Delete a single student from an existing section
    ResponseEntity<String> deleteStudentFromSection(String teacherName,
                                                    String courseName,
                                                    LocalDate date,
                                                    LocalTime timeFrom,
                                                    LocalTime timeTo,
                                                    String studentName);

    // 🔹 Delete multiple students from a section
    ResponseEntity<String> deleteMultipleStudentsFromSection(String teacherName,
                                                             String courseName,
                                                             LocalDate date,
                                                             LocalTime timeFrom,
                                                             LocalTime timeTo,
                                                             List<String> studentNames);


    ResponseEntity<Object> getSectionsByTeacherName(String teacherName);
    ResponseEntity<Object> getSectionsByCourseName(String courseName);


    ResponseEntity<String> addStudentToSection(String teacherName,
                                               String courseName,
                                               LocalDate date,
                                               LocalTime timeFrom,
                                               LocalTime timeTo,
                                               String studentName);

    ResponseEntity<String> addMultipleStudentsToSection(String teacherName,
                                                        String courseName,
                                                        LocalDate date,
                                                        LocalTime timeFrom,
                                                        LocalTime timeTo,
                                                        List<String> studentNames);

    ResponseEntity<String> markAllPresent(
            String teacherName,
            String courseName,
            LocalDate date,
            LocalTime timeFrom,
            LocalTime timeTo
    );

    ResponseEntity<String> changeSectionKey(SectionKey oldKey, SectionKey newKey);
}
