package com.example.findance.controller;

import com.example.findance.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/section")
public class SectionController {

    @Autowired
    private SectionService sectionService;

    /**
     * Create section.
     * Example body:
     * {
     *   "teacherName": "John",
     *   "courseName": "Maths",
     *   "date": "2025-10-28",
     *   "timeFrom": "09:00",
     *   "timeTo": "11:00",
     *   "students": ["rahul", "arjun"]
     * }
     */
    @PostMapping("/create")
    public ResponseEntity<String> createSection(@RequestBody Map<String, Object> body) {
        String teacherName = (String) body.get("teacherName");
        String courseName = (String) body.get("courseName");
        String dateStr = (String) body.get("date");
        String timeFromStr = (String) body.get("timeFrom");
        String timeToStr = (String) body.get("timeTo");
        List<String> students = (List<String>) body.get("students");

        LocalDate date = LocalDate.parse(dateStr);
        LocalTime timeFrom = LocalTime.parse(timeFromStr);
        LocalTime timeTo = LocalTime.parse(timeToStr);

        return sectionService.createSection(teacherName, courseName, date, timeFrom, timeTo, students);
    }

    /**
     * Mark (or update) attendance.
     * Example:
     * /section/mark-attendance?teacherName=John&courseName=Maths&date=2025-10-28&timeFrom=09:00&timeTo=11:00&studentName=Rahul&present=true
     */
    @PostMapping("/mark-attendance")
    public ResponseEntity<String> markAttendance(
            @RequestParam String teacherName,
            @RequestParam String courseName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeTo,
            @RequestParam String studentName,
            @RequestParam boolean present
    ) {
        return sectionService.markAttendance(teacherName, courseName, date, timeFrom, timeTo, studentName, present);
    }

    @GetMapping("/all")
    public ResponseEntity<Object> getAllSections() {
        return sectionService.getAllSections();
    }

    @GetMapping("/get")
    public ResponseEntity<Object> getSection(
            @RequestParam String teacherName,
            @RequestParam String courseName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeTo
    ) {
        return sectionService.getSection(teacherName, courseName, date, timeFrom, timeTo);
    }

    @GetMapping("/attendance/section")
    public ResponseEntity<Object> getAttendanceBySection(
            @RequestParam String teacherName,
            @RequestParam String courseName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeTo
    ) {
        return sectionService.getAttendanceBySection(teacherName, courseName, date, timeFrom, timeTo);
    }

    @GetMapping("/attendance/student")
    public ResponseEntity<Object> getAttendanceByStudent(@RequestParam String studentName) {
        return sectionService.getAttendanceByStudent(studentName);
    }

    // -------------------- DELETE ENDPOINTS --------------------

    /**
     * Delete entire section.
     * Example body:
     * {
     *   "teacherName": "John",
     *   "courseName": "Maths",
     *   "date": "2025-10-29",
     *   "timeFrom": "09:00",
     *   "timeTo": "10:00"
     * }
     */
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteSection(@RequestBody Map<String, Object> body) {
        String teacherName = (String) body.get("teacherName");
        String courseName = (String) body.get("courseName");
        LocalDate date = LocalDate.parse((String) body.get("date"));
        LocalTime timeFrom = LocalTime.parse((String) body.get("timeFrom"));
        LocalTime timeTo = LocalTime.parse((String) body.get("timeTo"));

        return sectionService.deleteSection(teacherName, courseName, date, timeFrom, timeTo);
    }

    /**
     * Delete a single student from a section.
     * Example body:
     * {
     *   "teacherName": "John",
     *   "courseName": "Maths",
     *   "date": "2025-10-29",
     *   "timeFrom": "09:00",
     *   "timeTo": "10:00",
     *   "studentName": "rahul"
     * }
     */
    @DeleteMapping("/delete-student")
    public ResponseEntity<String> deleteStudentFromSection(@RequestBody Map<String, Object> body) {
        String teacherName = (String) body.get("teacherName");
        String courseName = (String) body.get("courseName");
        LocalDate date = LocalDate.parse((String) body.get("date"));
        LocalTime timeFrom = LocalTime.parse((String) body.get("timeFrom"));
        LocalTime timeTo = LocalTime.parse((String) body.get("timeTo"));
        String studentName = (String) body.get("studentName");

        return sectionService.deleteStudentFromSection(teacherName, courseName, date, timeFrom, timeTo, studentName);
    }

    /**
     * Delete multiple students from a section.
     * Example body:
     * {
     *   "teacherName": "John",
     *   "courseName": "Maths",
     *   "date": "2025-10-29",
     *   "timeFrom": "09:00",
     *   "timeTo": "10:00",
     *   "studentNames": ["rahul", "vishnu", "deepak"]
     * }
     */
    @DeleteMapping("/delete-multiple-students")
    public ResponseEntity<String> deleteMultipleStudentsFromSection(@RequestBody Map<String, Object> body) {
        String teacherName = (String) body.get("teacherName");
        String courseName = (String) body.get("courseName");
        LocalDate date = LocalDate.parse((String) body.get("date"));
        LocalTime timeFrom = LocalTime.parse((String) body.get("timeFrom"));
        LocalTime timeTo = LocalTime.parse((String) body.get("timeTo"));
        List<String> studentNames = (List<String>) body.get("studentNames");

        return sectionService.deleteMultipleStudentsFromSection(teacherName, courseName, date, timeFrom, timeTo, studentNames);
    }


    // -------------------- FILTER BY TEACHER --------------------
    @GetMapping("/by-teacher")
    public ResponseEntity<Object> getSectionsByTeacherName(@RequestParam String teacherName) {
        return sectionService.getSectionsByTeacherName(teacherName);
    }

    // -------------------- FILTER BY COURSE --------------------
    @GetMapping("/by-course")
    public ResponseEntity<Object> getSectionsByCourseName(@RequestParam String courseName) {
        return sectionService.getSectionsByCourseName(courseName);
    }

    /**
     * Add a single student to a section.
     * Example body:
     * {
     *   "teacherName": "John",
     *   "courseName": "Maths",
     *   "date": "2025-10-29",
     *   "timeFrom": "09:00",
     *   "timeTo": "10:00",
     *   "studentName": "rahul"
     * }
     */
    @PostMapping("/add-student")
    public ResponseEntity<String> addStudentToSection(@RequestBody Map<String, Object> body) {
        String teacherName = (String) body.get("teacherName");
        String courseName = (String) body.get("courseName");
        LocalDate date = LocalDate.parse((String) body.get("date"));
        LocalTime timeFrom = LocalTime.parse((String) body.get("timeFrom"));
        LocalTime timeTo = LocalTime.parse((String) body.get("timeTo"));
        String studentName = (String) body.get("studentName");

        return sectionService.addStudentToSection(teacherName, courseName, date, timeFrom, timeTo, studentName);
    }

    /**
     * Add multiple students to a section.
     * Example body:
     * {
     *   "teacherName": "John",
     *   "courseName": "Maths",
     *   "date": "2025-10-29",
     *   "timeFrom": "09:00",
     *   "timeTo": "10:00",
     *   "studentNames": ["rahul", "vishnu", "deepak"]
     * }
     */
    @PostMapping("/add-multiple-students")
    public ResponseEntity<String> addMultipleStudentsToSection(@RequestBody Map<String, Object> body) {
        String teacherName = (String) body.get("teacherName");
        String courseName = (String) body.get("courseName");
        LocalDate date = LocalDate.parse((String) body.get("date"));
        LocalTime timeFrom = LocalTime.parse((String) body.get("timeFrom"));
        LocalTime timeTo = LocalTime.parse((String) body.get("timeTo"));
        List<String> studentNames = (List<String>) body.get("studentNames");

        return sectionService.addMultipleStudentsToSection(teacherName, courseName, date, timeFrom, timeTo, studentNames);
    }


    @PostMapping("/markAllPresent")
    public ResponseEntity<String> markAllPresent(@RequestBody Map<String, Object> payload) {
        try {
            String teacherName = (String) payload.get("teacherName");
            String courseName = (String) payload.get("courseName");
            LocalDate date = LocalDate.parse((String) payload.get("date"));
            LocalTime timeFrom = LocalTime.parse((String) payload.get("timeFrom"));
            LocalTime timeTo = LocalTime.parse((String) payload.get("timeTo"));

            return sectionService.markAllPresent(teacherName, courseName, date, timeFrom, timeTo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid request body: " + e.getMessage());
        }
    }


}
