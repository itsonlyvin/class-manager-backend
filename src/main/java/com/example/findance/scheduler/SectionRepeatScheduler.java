package com.example.findance.scheduler;

import com.example.findance.model.Attendance;
import com.example.findance.model.Section;
import com.example.findance.model.SectionKey;
import com.example.findance.model.Student;
import com.example.findance.repository.AttendanceRepository;
import com.example.findance.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SectionRepeatScheduler {

    private final SectionRepository sectionRepository;
    private final AttendanceRepository attendanceRepository;

    /**
     * Runs at midnight on the last day of each month.
     * Creates next-month copies of the latest repeatWeekly section versions.
     */
    @Scheduled(cron = "0 0 0 L * ?")
    public void generateNextMonthRepeatedSections() {
        List<Section> repeatingSections = sectionRepository.findAll()
                .stream()
                .filter(Section::isRepeatWeekly)
                .toList();

        if (repeatingSections.isEmpty()) {
            System.out.println("⚙️ No repeating sections found this month.");
            return;
        }

        // Group sections by teacher + course
        Map<String, List<Section>> grouped = repeatingSections.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getId().getTeacherName() + "_" + s.getId().getCourseName()
                ));

        YearMonth currentMonth = YearMonth.from(LocalDate.now());
        YearMonth nextMonth = currentMonth.plusMonths(1);
        LocalDate firstDayNextMonth = nextMonth.atDay(1);
        LocalDate lastDayNextMonth = nextMonth.atEndOfMonth();

        int totalCreated = 0;

        for (var entry : grouped.entrySet()) {
            // Find the latest section in this teacher-course group
            Section latestSection = entry.getValue().stream()
                    .max(Comparator.comparing(s -> s.getId().getDate()))
                    .orElse(null);

            if (latestSection == null) continue;

            SectionKey key = latestSection.getId();
            LocalDate originalDate = key.getDate();
            DayOfWeek targetDay = originalDate.getDayOfWeek();

            LocalDate nextDate = firstDayNextMonth.with(java.time.temporal.TemporalAdjusters.nextOrSame(targetDay));

            // Create all repeats for the next month
            while (!nextDate.isAfter(lastDayNextMonth)) {
                SectionKey newKey = new SectionKey(
                        key.getTeacherName(),
                        key.getCourseName(),
                        nextDate,
                        key.getTimeFrom(),
                        key.getTimeTo()
                );

                // Skip existing (if any)
                if (sectionRepository.existsById(newKey)) {
                    nextDate = nextDate.plusWeeks(1);
                    continue;
                }

                // ✅ Copy full section
                Section newSection = new Section();
                newSection.setId(newKey);
                newSection.setRepeatWeekly(true);
                newSection.setAdminRemark(latestSection.getAdminRemark());
                sectionRepository.save(newSection);

                // ✅ Copy all students from the *latest* attendance list
                List<Attendance> latestAttendance = attendanceRepository.findBySectionKey(key);
                for (Attendance att : latestAttendance) {
                    Student student = att.getStudent();
                    Attendance newAtt = new Attendance();
                    newAtt.setSectionKey(newKey);
                    newAtt.setStudent(student);
                    newAtt.setPresent(false);
                    attendanceRepository.save(newAtt);
                }

                totalCreated++;
                nextDate = nextDate.plusWeeks(1);
            }
        }

        System.out.println("✅ Next month sections created: " + totalCreated + " (" + LocalDate.now() + ")");
    }
}
