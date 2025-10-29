package com.example.findance.service.impl;

import com.example.findance.model.*;
import com.example.findance.repository.*;
import com.example.findance.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SectionServiceImpl implements SectionService {

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CoursesRepository coursesRepository;

    // ---------- Create Section ----------
    @Override
    public ResponseEntity<String> createSection(String teacherName,
                                                String courseName,
                                                LocalDate date,
                                                LocalTime timeFrom,
                                                LocalTime timeTo,
                                                List<String> studentNames) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Teacher, course, date and time are required.");
            }

            String t = teacherName.toLowerCase(Locale.ROOT).trim();
            String c = courseName.toLowerCase(Locale.ROOT).trim();

            // validate teacher
            var teacherOpt = teacherRepository.findById(t);
            if (teacherOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid teacher. Not found.");
            }

            // validate course
            var courseOpt = coursesRepository.findById(c);
            if (courseOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid course. Not found.");
            }

            SectionKey key = new SectionKey(t, c, date, timeFrom, timeTo);

            if (sectionRepository.existsById(key)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        String.format("Section already exists for %s - %s on %s (%s to %s).",
                                teacherName, courseName, date.toString(), timeFrom.toString(), timeTo.toString()));
            }

            // create section record
            Section section = new Section();
            section.setId(key);
            sectionRepository.save(section);

            // If initial student list provided, add attendance records (present=false by default)
            if (studentNames != null && !studentNames.isEmpty()) {
                List<String> errors = new ArrayList<>();
                for (String sNameRaw : studentNames) {
                    if (sNameRaw == null) continue;
                    String sName = sNameRaw.toLowerCase(Locale.ROOT).trim();
                    var studentOpt = studentRepository.findById(sName);
                    if (studentOpt.isEmpty()) {
                        errors.add("Student not found: " + sNameRaw);
                        continue;
                    }
                    Student student = studentOpt.get();
                    // avoid duplicate attendance entries
                    Optional<Attendance> existing = attendanceRepository.findBySectionKeyAndStudent(key, student);
                    if (existing.isPresent()) continue;
                    Attendance att = new Attendance();
                    att.setSectionKey(key);
                    att.setStudent(student);
                    att.setPresent(false); // default
                    attendanceRepository.save(att);
                }
                if (!errors.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.CREATED)
                            .body("Section created but some students not added: " + String.join(", ", errors));
                }
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Section created successfully for " + teacherName + " - " + courseName + " on " + date.toString());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating section: " + e.getMessage());
        }
    }

    // ---------- Mark Attendance ----------
    @Override
    public ResponseEntity<String> markAttendance(String teacherName,
                                                 String courseName,
                                                 LocalDate date,
                                                 LocalTime timeFrom,
                                                 LocalTime timeTo,
                                                 String studentName,
                                                 boolean present) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null || studentName == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All section identifying fields and studentName are required.");
            }

            String t = teacherName.toLowerCase(Locale.ROOT).trim();
            String c = courseName.toLowerCase(Locale.ROOT).trim();
            String s = studentName.toLowerCase(Locale.ROOT).trim();

            SectionKey key = new SectionKey(t, c, date, timeFrom, timeTo);
            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Section not found.");
            }

            var studentOpt = studentRepository.findById(s);
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Student not found.");
            }
            Student student = studentOpt.get();

            Optional<Attendance> existing = attendanceRepository.findBySectionKeyAndStudent(key, student);
            if (existing.isPresent()) {
                Attendance att = existing.get();
                att.setPresent(present);
                attendanceRepository.save(att);
                return ResponseEntity.ok("Attendance updated successfully.");
            } else {
                Attendance attendance = new Attendance();
                attendance.setSectionKey(key);
                attendance.setStudent(student);
                attendance.setPresent(present);
                attendanceRepository.save(attendance);
                return ResponseEntity.status(HttpStatus.CREATED).body("Attendance marked successfully.");
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error marking attendance: " + e.getMessage());
        }
    }

    // ---------- Get all sections ----------
    @Override
    public ResponseEntity<Object> getAllSections() {
        try {
            List<Section> sections = sectionRepository.findAll();
            if (sections.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No sections found.");
            }

            // Map to readable DTO-like structure
            List<Map<String, Object>> out = sections.stream().map(section -> {
                SectionKey k = section.getId();
                Map<String, Object> m = new HashMap<>();
                m.put("teacherName", k.getTeacherName());
                m.put("courseName", k.getCourseName());
                m.put("date", k.getDate());
                m.put("timeFrom", k.getTimeFrom());
                m.put("timeTo", k.getTimeTo());
                // student list from attendance entries
                List<Attendance> attends = attendanceRepository.findBySectionKey(k);
                List<String> students = attends.stream()
                        .map(a -> a.getStudent().getStudentName())
                        .collect(Collectors.toList());
                m.put("students", students);
                return m;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(out);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching sections: " + e.getMessage());
        }
    }

    // ---------- Get one section ----------
    @Override
    public ResponseEntity<Object> getSection(String teacherName,
                                             String courseName,
                                             LocalDate date,
                                             LocalTime timeFrom,
                                             LocalTime timeTo) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All section identifying fields are required.");
            }

            SectionKey key = new SectionKey(teacherName.toLowerCase(Locale.ROOT).trim(),
                    courseName.toLowerCase(Locale.ROOT).trim(),
                    date, timeFrom, timeTo);

            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found.");
            }

            Section section = sectionOpt.get();
            Map<String, Object> m = new HashMap<>();
            m.put("teacherName", key.getTeacherName());
            m.put("courseName", key.getCourseName());
            m.put("date", key.getDate());
            m.put("timeFrom", key.getTimeFrom());
            m.put("timeTo", key.getTimeTo());

            List<Attendance> attends = attendanceRepository.findBySectionKey(key);
            List<Map<String, Object>> attendanceList = attends.stream().map(a -> {
                Map<String, Object> am = new HashMap<>();
                am.put("studentName", a.getStudent().getStudentName());
                am.put("present", a.isPresent());
                return am;
            }).collect(Collectors.toList());

            m.put("attendance", attendanceList);
            return ResponseEntity.ok(m);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching section: " + e.getMessage());
        }
    }

    // ---------- Get attendance by section ----------
    @Override
    public ResponseEntity<Object> getAttendanceBySection(String teacherName,
                                                         String courseName,
                                                         LocalDate date,
                                                         LocalTime timeFrom,
                                                         LocalTime timeTo) {
        try {
            SectionKey key = new SectionKey(
                    teacherName.toLowerCase(Locale.ROOT).trim(),
                    courseName.toLowerCase(Locale.ROOT).trim(),
                    date,
                    timeFrom,
                    timeTo
            );

            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found.");
            }

            List<Attendance> attends = attendanceRepository.findBySectionKey(key);
            if (attends.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No attendance records found for this section.");
            }

            List<Map<String, Object>> out = attends.stream().map(a -> {
                Map<String, Object> m = new HashMap<>();
                m.put("studentName", a.getStudent().getStudentName());
                m.put("present", a.isPresent());
                return m;
            }).collect(Collectors.toList());

            Map<String, Object> resp = new HashMap<>();
            resp.put("section", Map.of(
                    "teacherName", key.getTeacherName(),
                    "courseName", key.getCourseName(),
                    "date", key.getDate(),
                    "timeFrom", key.getTimeFrom(),
                    "timeTo", key.getTimeTo()
            ));
            resp.put("attendance", out);

            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching attendance: " + e.getMessage());
        }
    }

    // ---------- Get attendance by student ----------
    @Override
    public ResponseEntity<Object> getAttendanceByStudent(String studentName) {
        try {
            if (studentName == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("studentName is required.");
            }
            String s = studentName.toLowerCase(Locale.ROOT).trim();
            var studentOpt = studentRepository.findById(s);
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found.");
            }
            Student student = studentOpt.get();
            List<Attendance> attends = attendanceRepository.findByStudent(student);
            if (attends.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No attendance records found for this student.");
            }

            List<Map<String, Object>> out = attends.stream().map(a -> {
                Map<String, Object> m = new HashMap<>();
                SectionKey k = a.getSectionKey();
                m.put("teacherName", k.getTeacherName());
                m.put("courseName", k.getCourseName());
                m.put("date", k.getDate());
                m.put("timeFrom", k.getTimeFrom());
                m.put("timeTo", k.getTimeTo());
                m.put("present", a.isPresent());
                return m;
            }).collect(Collectors.toList());

            Map<String, Object> resp = new HashMap<>();
            resp.put("studentName", student.getStudentName());
            resp.put("attendanceRecords", out);

            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching attendance by student: " + e.getMessage());
        }
    }


    // ---------- Delete an entire section ----------
    @Override
    public ResponseEntity<String> deleteSection(String teacherName,
                                                String courseName,
                                                LocalDate date,
                                                LocalTime timeFrom,
                                                LocalTime timeTo) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All section identifying fields are required.");
            }

            SectionKey key = new SectionKey(
                    teacherName.toLowerCase(Locale.ROOT).trim(),
                    courseName.toLowerCase(Locale.ROOT).trim(),
                    date,
                    timeFrom,
                    timeTo
            );

            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found.");
            }

            // Delete all attendance records linked to the section first
            attendanceRepository.deleteAll(attendanceRepository.findBySectionKey(key));

            // Delete section
            sectionRepository.deleteById(key);

            return ResponseEntity.ok("Section deleted successfully.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting section: " + e.getMessage());
        }
    }

    // ---------- Delete a single student from a section ----------
    @Override
    public ResponseEntity<String> deleteStudentFromSection(String teacherName,
                                                           String courseName,
                                                           LocalDate date,
                                                           LocalTime timeFrom,
                                                           LocalTime timeTo,
                                                           String studentName) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null || studentName == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All section identifying fields and studentName are required.");
            }

            String s = studentName.toLowerCase(Locale.ROOT).trim();
            SectionKey key = new SectionKey(
                    teacherName.toLowerCase(Locale.ROOT).trim(),
                    courseName.toLowerCase(Locale.ROOT).trim(),
                    date,
                    timeFrom,
                    timeTo
            );

            var studentOpt = studentRepository.findById(s);
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found.");
            }
            Student student = studentOpt.get();

            Optional<Attendance> existing = attendanceRepository.findBySectionKeyAndStudent(key, student);
            if (existing.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("This student is not part of the specified section.");
            }

            attendanceRepository.delete(existing.get());
            return ResponseEntity.ok("Student removed from section successfully.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error removing student from section: " + e.getMessage());
        }
    }

    // ---------- Delete multiple students from a section ----------
    @Override
    public ResponseEntity<String> deleteMultipleStudentsFromSection(String teacherName,
                                                                    String courseName,
                                                                    LocalDate date,
                                                                    LocalTime timeFrom,
                                                                    LocalTime timeTo,
                                                                    List<String> studentNames) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null || studentNames == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All section identifying fields and studentNames list are required.");
            }

            SectionKey key = new SectionKey(
                    teacherName.toLowerCase(Locale.ROOT).trim(),
                    courseName.toLowerCase(Locale.ROOT).trim(),
                    date,
                    timeFrom,
                    timeTo
            );

            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found.");
            }

            List<String> notFoundStudents = new ArrayList<>();
            int deletedCount = 0;

            for (String sNameRaw : studentNames) {
                if (sNameRaw == null) continue;
                String s = sNameRaw.toLowerCase(Locale.ROOT).trim();
                var studentOpt = studentRepository.findById(s);
                if (studentOpt.isEmpty()) {
                    notFoundStudents.add(sNameRaw);
                    continue;
                }
                Student student = studentOpt.get();
                Optional<Attendance> existing = attendanceRepository.findBySectionKeyAndStudent(key, student);
                if (existing.isPresent()) {
                    attendanceRepository.delete(existing.get());
                    deletedCount++;
                } else {
                    notFoundStudents.add(sNameRaw);
                }
            }

            String message = "Deleted " + deletedCount + " student(s) from section.";
            if (!notFoundStudents.isEmpty()) {
                message += " Not found or not in section: " + String.join(", ", notFoundStudents);
            }

            return ResponseEntity.ok(message);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting multiple students: " + e.getMessage());
        }
    }


    @Override
    public ResponseEntity<Object> getSectionsByTeacherName(String teacherName) {
        try {
            if (teacherName == null || teacherName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Teacher name cannot be empty.");
            }

            String normalizedName = teacherName.trim().toLowerCase();
            List<Section> sections = sectionRepository.findByTeacherNameIgnoreCase(normalizedName);

            if (sections.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No sections found for teacher: " + teacherName);
            }

            return ResponseEntity.ok(sections);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching sections by teacher name: " + e.getMessage());
        }
    }

    @Override
    public ResponseEntity<Object> getSectionsByCourseName(String courseName) {
        try {
            if (courseName == null || courseName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Course name cannot be empty.");
            }

            String normalizedCourse = courseName.trim().toLowerCase();
            List<Section> sections = sectionRepository.findByCourseNameIgnoreCase(normalizedCourse);

            if (sections.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No sections found for course: " + courseName);
            }

            return ResponseEntity.ok(sections);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching sections by course name: " + e.getMessage());
        }
    }

    // ---------- Add a single student to a section ----------
    @Override
    public ResponseEntity<String> addStudentToSection(String teacherName,
                                                      String courseName,
                                                      LocalDate date,
                                                      LocalTime timeFrom,
                                                      LocalTime timeTo,
                                                      String studentName) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null || studentName == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All section identifying fields and studentName are required.");
            }

            String t = teacherName.toLowerCase(Locale.ROOT).trim();
            String c = courseName.toLowerCase(Locale.ROOT).trim();
            String s = studentName.toLowerCase(Locale.ROOT).trim();

            SectionKey key = new SectionKey(t, c, date, timeFrom, timeTo);
            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found.");
            }

            var studentOpt = studentRepository.findById(s);
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found.");
            }

            Student student = studentOpt.get();
            Optional<Attendance> existing = attendanceRepository.findBySectionKeyAndStudent(key, student);
            if (existing.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Student already exists in this section.");
            }

            Attendance attendance = new Attendance();
            attendance.setSectionKey(key);
            attendance.setStudent(student);
            attendance.setPresent(false); // default
            attendanceRepository.save(attendance);

            return ResponseEntity.status(HttpStatus.CREATED).body("Student added successfully to section.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error adding student to section: " + e.getMessage());
        }
    }

    // ---------- Add multiple students to a section ----------
    @Override
    public ResponseEntity<String> addMultipleStudentsToSection(String teacherName,
                                                               String courseName,
                                                               LocalDate date,
                                                               LocalTime timeFrom,
                                                               LocalTime timeTo,
                                                               List<String> studentNames) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null || studentNames == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("All section identifying fields and studentNames list are required.");
            }

            String t = teacherName.toLowerCase(Locale.ROOT).trim();
            String c = courseName.toLowerCase(Locale.ROOT).trim();

            SectionKey key = new SectionKey(t, c, date, timeFrom, timeTo);
            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found.");
            }

            int addedCount = 0;
            List<String> skipped = new ArrayList<>();

            for (String sNameRaw : studentNames) {
                if (sNameRaw == null) continue;
                String s = sNameRaw.toLowerCase(Locale.ROOT).trim();
                var studentOpt = studentRepository.findById(s);
                if (studentOpt.isEmpty()) {
                    skipped.add("Student not found: " + sNameRaw);
                    continue;
                }

                Student student = studentOpt.get();
                Optional<Attendance> existing = attendanceRepository.findBySectionKeyAndStudent(key, student);
                if (existing.isPresent()) {
                    skipped.add("Already exists: " + sNameRaw);
                    continue;
                }

                Attendance att = new Attendance();
                att.setSectionKey(key);
                att.setStudent(student);
                att.setPresent(false);
                attendanceRepository.save(att);
                addedCount++;
            }

            String message = "Added " + addedCount + " student(s) successfully.";
            if (!skipped.isEmpty()) {
                message += " Skipped: " + String.join(", ", skipped);
            }

            return ResponseEntity.ok(message);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error adding multiple students to section: " + e.getMessage());
        }
    }


    @Override
    public ResponseEntity<String> markAllPresent(String teacherName,
                                                 String courseName,
                                                 LocalDate date,
                                                 LocalTime timeFrom,
                                                 LocalTime timeTo) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("All section identifying fields are required.");
            }

            String t = teacherName.toLowerCase(Locale.ROOT).trim();
            String c = courseName.toLowerCase(Locale.ROOT).trim();

            SectionKey key = new SectionKey(t, c, date, timeFrom, timeTo);
            var sectionOpt = sectionRepository.findById(key);
            if (sectionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Section not found.");
            }

            List<Attendance> attendances = attendanceRepository.findBySectionKey(key);
            if (attendances.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No students found in this section.");
            }

            // mark all as present
            for (Attendance att : attendances) {
                att.setPresent(true);
            }
            attendanceRepository.saveAll(attendances);

            return ResponseEntity.ok("All students marked present successfully.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error marking all present: " + e.getMessage());
        }
    }


}
