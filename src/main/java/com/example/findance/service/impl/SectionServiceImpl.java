package com.example.findance.service.impl;

import com.example.findance.model.*;
import com.example.findance.repository.*;
import com.example.findance.service.SectionService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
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


    @Override
    public ResponseEntity<String> createSection(String teacherName,
                                                String courseName,
                                                LocalDate date,
                                                LocalTime timeFrom,
                                                LocalTime timeTo,
                                                List<String> studentNames,
                                                boolean repeatWeekly,
                                                Integer repeatCount,
                                                String adminRemark) {
        try {
            if (teacherName == null || courseName == null || date == null || timeFrom == null || timeTo == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Teacher, course, date and time are required.");
            }

            String t = teacherName.toLowerCase(Locale.ROOT).trim();
            String c = courseName.toLowerCase(Locale.ROOT).trim();

            // Validate teacher & course
            if (teacherRepository.findById(t).isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid teacher: " + teacherName);
            }
            if (coursesRepository.findById(c).isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid course: " + courseName);
            }

            SectionKey key = new SectionKey(t, c, date, timeFrom, timeTo);
            if (sectionRepository.existsById(key)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Section already exists for " + teacherName + " - " + courseName + " on " + date);
            }

            // 🧱 Create the main section
            Section section = new Section();
            section.setId(key);
            section.setRepeatWeekly(repeatWeekly); // only marks for scheduler
            section.setAdminRemark(adminRemark != null ? adminRemark.trim() : "");
            sectionRepository.save(section);

            // 🧑‍🎓 Add students for main section
            if (studentNames != null && !studentNames.isEmpty()) {
                for (String sNameRaw : studentNames) {
                    if (sNameRaw == null) continue;
                    String sName = sNameRaw.toLowerCase(Locale.ROOT).trim();
                    var studentOpt = studentRepository.findById(sName);
                    if (studentOpt.isEmpty()) continue;

                    Student student = studentOpt.get();
                    if (attendanceRepository.findBySectionKeyAndStudent(key, student).isEmpty()) {
                        Attendance att = new Attendance();
                        att.setSectionKey(key);
                        att.setStudent(student);
                        att.setPresent(false);
                        attendanceRepository.save(att);
                    }
                }
            }

            // 🗓️ Handle repeatCount for current month only (independent of repeatWeekly)
            if (repeatCount != null && repeatCount > 0) {
                YearMonth month = YearMonth.from(date);
                LocalDate endOfMonth = month.atEndOfMonth();

                LocalDate nextDate = date.plusWeeks(1);
                int created = 0;

                while (!nextDate.isAfter(endOfMonth) && created < repeatCount - 1) {
                    if (nextDate.getMonthValue() != date.getMonthValue()) break;

                    SectionKey repeatKey = new SectionKey(t, c, nextDate, timeFrom, timeTo);
                    if (!sectionRepository.existsById(repeatKey)) {
                        Section repeatSection = new Section();
                        repeatSection.setId(repeatKey);
                        repeatSection.setRepeatWeekly(repeatWeekly);
                        repeatSection.setAdminRemark(adminRemark != null ? adminRemark.trim() : "");
                        sectionRepository.save(repeatSection);

                        // Copy students
                        if (studentNames != null && !studentNames.isEmpty()) {
                            for (String sNameRaw : studentNames) {
                                if (sNameRaw == null) continue;
                                String sName = sNameRaw.toLowerCase(Locale.ROOT).trim();
                                var studentOpt = studentRepository.findById(sName);
                                if (studentOpt.isEmpty()) continue;

                                Student student = studentOpt.get();
                                if (attendanceRepository.findBySectionKeyAndStudent(repeatKey, student).isEmpty()) {
                                    Attendance att = new Attendance();
                                    att.setSectionKey(repeatKey);
                                    att.setStudent(student);
                                    att.setPresent(false);
                                    attendanceRepository.save(att);
                                }
                            }
                        }
                    }

                    nextDate = nextDate.plusWeeks(1);
                    created++;
                }

                System.out.println("✅ Created " + created + " repeat sections for current month (" +
                        month.getMonth() + ") for " + teacherName + " - " + courseName);
            } else {
                System.out.println("⏹ No repeats created (repeatCount=" + repeatCount + ")");
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Section created successfully with adminRemark: " + adminRemark +
                            " (repeatWeekly=" + repeatWeekly + ", repeatCount=" + repeatCount + ")");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating section: " + e.getMessage());
        }
    }





    @Transactional
    @Override
    public ResponseEntity<String> updateSection(String oldTeacherName,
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
                                                String adminRemark) {
        try {
            if (oldTeacherName == null || oldCourseName == null || oldDate == null ||
                    oldTimeFrom == null || oldTimeTo == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Old section details are required.");
            }

            // Normalize
            String oldT = oldTeacherName.toLowerCase(Locale.ROOT).trim();
            String oldC = oldCourseName.toLowerCase(Locale.ROOT).trim();
            String newT = (newTeacherName != null ? newTeacherName.toLowerCase(Locale.ROOT).trim() : oldT);
            String newC = (newCourseName != null ? newCourseName.toLowerCase(Locale.ROOT).trim() : oldC);
            LocalDate newD = (newDate != null ? newDate : oldDate);
            LocalTime newFrom = (newTimeFrom != null ? newTimeFrom : oldTimeFrom);
            LocalTime newTo = (newTimeTo != null ? newTimeTo : oldTimeTo);

            SectionKey oldKey = new SectionKey(oldT, oldC, oldDate, oldTimeFrom, oldTimeTo);
            Optional<Section> existingOpt = sectionRepository.findById(oldKey);
            if (existingOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Section not found for update.");
            }

            // Validate teacher/course
            if (!teacherRepository.existsById(newT)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid new teacher: " + newTeacherName);
            }
            if (!coursesRepository.existsById(newC)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid new course: " + newCourseName);
            }

            SectionKey newKey = new SectionKey(newT, newC, newD, newFrom, newTo);
            Section updatedSection = existingOpt.get();

            // Migrate attendance if key changes
            if (!newKey.equals(oldKey)) {
                List<Attendance> oldAttendanceList = attendanceRepository.findBySectionKey(oldKey);
                sectionRepository.deleteById(oldKey);
                updatedSection.setId(newKey);
                sectionRepository.save(updatedSection);

                for (Attendance att : oldAttendanceList) {
                    att.setSectionKey(newKey);
                    attendanceRepository.save(att);
                }
            }

            // Update metadata
            if (repeatWeekly != null) updatedSection.setRepeatWeekly(repeatWeekly);
            if (adminRemark != null && !adminRemark.trim().isEmpty())
                updatedSection.setAdminRemark(adminRemark.trim());
            sectionRepository.save(updatedSection);

            // Normalize student lists
            Set<String> oldSet = oldStudentNames != null
                    ? oldStudentNames.stream().filter(Objects::nonNull)
                    .map(s -> s.toLowerCase(Locale.ROOT).trim())
                    .collect(Collectors.toSet())
                    : new HashSet<>();

            Set<String> newSet = newStudentNames != null
                    ? newStudentNames.stream().filter(Objects::nonNull)
                    .map(s -> s.toLowerCase(Locale.ROOT).trim())
                    .collect(Collectors.toSet())
                    : new HashSet<>();

            Set<String> toRemove = new HashSet<>(oldSet);
            toRemove.removeAll(newSet);

            Set<String> toAdd = new HashSet<>(newSet);
            toAdd.removeAll(oldSet);

            // Remove old students from current section
            if (!toRemove.isEmpty()) {
                attendanceRepository.deleteBySectionKeyAndStudentNames(newKey, toRemove);
            }

            // Add new students to current section
            List<String> notFound = new ArrayList<>();
            for (String sName : toAdd) {
                var studentOpt = studentRepository.findById(sName);
                if (studentOpt.isEmpty()) {
                    notFound.add(sName);
                    continue;
                }
                Student student = studentOpt.get();
                if (attendanceRepository.findBySectionKeyAndStudent(newKey, student).isPresent())
                    continue;

                Attendance att = new Attendance();
                att.setSectionKey(newKey);
                att.setStudent(student);
                att.setPresent(false);
                attendanceRepository.save(att);
            }

            // ✅ Only update FUTURE sections for the same month
            YearMonth currentMonth = YearMonth.from(newD);
            LocalDate endOfMonth = currentMonth.atEndOfMonth();

            List<Section> futureSections = sectionRepository.findAll().stream()
                    .filter(sec -> sec.getId().getTeacherName().equalsIgnoreCase(newT))
                    .filter(sec -> sec.getId().getCourseName().equalsIgnoreCase(newC))
                    .filter(sec -> !sec.getId().getDate().isBefore(newD)) // >= this section date
                    .filter(sec -> !sec.getId().getDate().isAfter(endOfMonth))
                    .filter(sec -> !sec.getId().equals(newKey)) // skip current
                    .toList();

            int repeatUpdated = 0;

            for (Section sec : futureSections) {
                SectionKey key = sec.getId();

                // update meta info
                sec.setRepeatWeekly(updatedSection.isRepeatWeekly());
                sec.setAdminRemark(updatedSection.getAdminRemark());
                sec.getId().setTimeFrom(newFrom);
                sec.getId().setTimeTo(newTo);
                sectionRepository.save(sec);

                // attendance updates
                Set<String> existingStudents = attendanceRepository.findBySectionKey(key)
                        .stream().map(a -> a.getStudent().getStudentName().toLowerCase()).collect(Collectors.toSet());

                // Add new students
                for (String sName : toAdd) {
                    if (!existingStudents.contains(sName)) {
                        var studentOpt = studentRepository.findById(sName);
                        if (studentOpt.isPresent()) {
                            Attendance att = new Attendance();
                            att.setSectionKey(key);
                            att.setStudent(studentOpt.get());
                            att.setPresent(false);
                            attendanceRepository.save(att);
                        }
                    }
                }

                // Remove students if necessary
                List<String> toRemoveFuture = existingStudents.stream()
                        .filter(s -> !newSet.contains(s))
                        .collect(Collectors.toList());

                if (!toRemoveFuture.isEmpty()) {
                    attendanceRepository.deleteBySectionKeyAndStudentNames(key, new HashSet<>(toRemoveFuture));
                }

                repeatUpdated++;
            }

            System.out.println("✅ Updated " + repeatUpdated + " future sections for " + newT + " - " + newC);

            return ResponseEntity.status(HttpStatus.OK)
                    .body("Section updated successfully. Updated " + repeatUpdated +
                            " future repeats (adminRemark=" + updatedSection.getAdminRemark() + ").");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating section: " + e.getMessage());
        }
    }





    private void createRepeatSectionWithStudents(SectionKey repeatKey, Section originalSection, List<String> studentNames) {
        if (sectionRepository.existsById(repeatKey)) return;

        Section repeatSection = new Section();
        repeatSection.setId(repeatKey);
        repeatSection.setRepeatWeekly(true);
        repeatSection.setAdminRemark(originalSection.getAdminRemark());
        sectionRepository.save(repeatSection);

        // ✅ Copy students
        if (studentNames != null && !studentNames.isEmpty()) {
            for (String sNameRaw : studentNames) {
                if (sNameRaw == null) continue;
                String sName = sNameRaw.toLowerCase(Locale.ROOT).trim();
                var studentOpt = studentRepository.findById(sName);
                if (studentOpt.isEmpty()) continue;

                Student student = studentOpt.get();
                Attendance att = new Attendance();
                att.setSectionKey(repeatKey);
                att.setStudent(student);
                att.setPresent(false);

                attendanceRepository.save(att);
            }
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



    @Override
    public ResponseEntity<Object> getAllSections() {
        try {
            List<Section> sections = sectionRepository.findAll();
            if (sections.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No sections found.");
            }

            // Map each section to a structured DTO-like map
            List<Map<String, Object>> out = sections.stream().map(section -> {
                SectionKey k = section.getId();
                Map<String, Object> m = new HashMap<>();

                m.put("teacherName", k.getTeacherName());
                m.put("courseName", k.getCourseName());
                m.put("date", k.getDate());
                m.put("timeFrom", k.getTimeFrom());
                m.put("timeTo", k.getTimeTo());
                m.put("repeatWeekly", section.isRepeatWeekly());
                m.put("adminRemark", section.getAdminRemark() != null ? section.getAdminRemark() : "");

                // 📅 Calculate how many times this teacher-course combination repeats this month
                YearMonth targetMonth = YearMonth.from(k.getDate());
                LocalDate startOfMonth = targetMonth.atDay(1);
                LocalDate endOfMonth = targetMonth.atEndOfMonth();

                long repeatCount = sections.stream()
                        .filter(s -> s.getId().getTeacherName().equalsIgnoreCase(k.getTeacherName()))
                        .filter(s -> s.getId().getCourseName().equalsIgnoreCase(k.getCourseName()))
                        .filter(s -> !s.getId().getDate().isBefore(startOfMonth) && !s.getId().getDate().isAfter(endOfMonth))
                        .count();

                m.put("repeatCountInMonth", repeatCount);

                // 🧾 Attendance details
                List<Attendance> attends = attendanceRepository.findBySectionKey(k);
                List<Map<String, Object>> attendanceList = attends.stream().map(a -> {
                    Map<String, Object> am = new HashMap<>();
                    am.put("studentName", a.getStudent().getStudentName());
                    am.put("present", a.isPresent());
                  //  am.put("adminRemark", a.getAdminRemark() != null ? a.getAdminRemark() : "");
                    return am;
                }).collect(Collectors.toList());

                m.put("attendance", attendanceList);

                // Include student list separately for easy quick view
                List<String> students = attends.stream()
                        .map(a -> a.getStudent().getStudentName())
                        .distinct()
                        .collect(Collectors.toList());
                m.put("students", students);

                return m;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(out);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching sections: " + e.getMessage());
        }
    }

    @Override
    public ResponseEntity<Object> getSection(String teacherName,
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

            Section section = sectionOpt.get();

            // 📅 Calculate repeat count (same teacher & course within the same month)
            YearMonth targetMonth = YearMonth.from(date);
            LocalDate startOfMonth = targetMonth.atDay(1);
            LocalDate endOfMonth = targetMonth.atEndOfMonth();

            long repeatCount = sectionRepository.findAll().stream()
                    .filter(s -> s.getId().getTeacherName().equalsIgnoreCase(t))
                    .filter(s -> s.getId().getCourseName().equalsIgnoreCase(c))
                    .filter(s -> !s.getId().getDate().isBefore(startOfMonth) && !s.getId().getDate().isAfter(endOfMonth))
                    .count();

            // 🧾 Prepare response map
            Map<String, Object> response = new HashMap<>();
            response.put("teacherName", section.getId().getTeacherName());
            response.put("courseName", section.getId().getCourseName());
            response.put("date", section.getId().getDate());
            response.put("timeFrom", section.getId().getTimeFrom());
            response.put("timeTo", section.getId().getTimeTo());
            response.put("repeatWeekly", section.isRepeatWeekly());
            response.put("adminRemark", section.getAdminRemark() != null ? section.getAdminRemark() : "");
            response.put("repeatCountInMonth", repeatCount);

            // 🧑‍🎓 Attendance details
            List<Attendance> attendanceList = attendanceRepository.findBySectionKey(key);
            List<Map<String, Object>> attendanceDetails = attendanceList.stream().map(a -> {
                Map<String, Object> map = new HashMap<>();
                map.put("studentName", a.getStudent().getStudentName());
                map.put("present", a.isPresent());
              //  map.put("adminRemark", a.getAdminRemark() != null ? a.getAdminRemark() : "");
                return map;
            }).collect(Collectors.toList());

            response.put("attendance", attendanceDetails);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching section: " + e.getMessage());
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
