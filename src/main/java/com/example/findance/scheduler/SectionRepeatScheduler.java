package com.example.findance.scheduler;

import com.example.findance.model.Attendance;
import com.example.findance.model.Section;
import com.example.findance.model.SectionKey;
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

        // FIXED: Group by teacher + course + timeFrom + timeTo
        Map<String, List<Section>> grouped = repeatingSections.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getId().getTeacherName() + "_"
                                + s.getId().getCourseName() + "_"
                                + s.getId().getTimeFrom() + "_"
                                + s.getId().getTimeTo()
                ));

        YearMonth currentMonth = YearMonth.from(LocalDate.now());
        YearMonth nextMonth = currentMonth.plusMonths(1);

        LocalDate firstDayNextMonth = nextMonth.atDay(1);
        LocalDate lastDayNextMonth = nextMonth.atEndOfMonth();

        int totalCreated = 0;

        for (var entry : grouped.entrySet()) {

            // Find the latest section in this teacher-course-timeslot group
            Section latestSection = entry.getValue().stream()
                    .max(Comparator.comparing(s -> s.getId().getDate()))
                    .orElse(null);

            if (latestSection == null) continue;

            SectionKey key = latestSection.getId();
            DayOfWeek targetDay = key.getDate().getDayOfWeek();

            // Find the first matching weekday in next month
            LocalDate nextDate = firstDayNextMonth.with(
                    java.time.temporal.TemporalAdjusters.nextOrSame(targetDay)
            );

            // Generate weekly repeats until end of next month
            while (!nextDate.isAfter(lastDayNextMonth)) {

                SectionKey newKey = new SectionKey(
                        key.getTeacherName(),
                        key.getCourseName(),
                        nextDate,
                        key.getTimeFrom(),
                        key.getTimeTo()
                );

                // Skip if exists
                if (sectionRepository.existsById(newKey)) {
                    nextDate = nextDate.plusWeeks(1);
                    continue;
                }

                // Create new section
                Section newSection = new Section();
                newSection.setId(newKey);
                newSection.setRepeatWeekly(true);
                newSection.setAdminRemark(latestSection.getAdminRemark());
                sectionRepository.save(newSection);

                // Copy students from latest attendance
                List<Attendance> latestAttendance = attendanceRepository.findBySectionKey(key);
                for (Attendance att : latestAttendance) {

                    Attendance newAtt = new Attendance();
                    newAtt.setSectionKey(newKey);
                    newAtt.setStudent(att.getStudent());
                    newAtt.setPresent(false);

                    attendanceRepository.save(newAtt);
                }

                totalCreated++;
                nextDate = nextDate.plusWeeks(1);
            }
        }

        System.out.println("✅ Next month sections created: "
                + totalCreated + " for " + nextMonth);
    }
}
