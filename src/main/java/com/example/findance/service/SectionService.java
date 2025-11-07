package com.example.findance.service;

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




    ResponseEntity<String> updateSection(String oldTeacherName,
                                         String oldCourseName,
                                         LocalDate oldDate,
                                         LocalTime oldTimeFrom,
                                         LocalTime oldTimeTo,
                                         String newTeacherName,
                                         String newCourseName,
                                         LocalDate newDate,
                                         LocalTime newTimeFrom,
                                         LocalTime newTimeTo,
                                         List<String> oldStudentNames,
                                         List<String> newStudentNames,
                                         Boolean repeatWeekly,
                                         Integer repeatCount,
                                         String adminRemark);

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

}
