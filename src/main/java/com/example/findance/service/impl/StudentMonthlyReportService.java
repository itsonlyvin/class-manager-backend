package com.example.findance.service.impl;

import com.example.findance.model.*;
import com.example.findance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentMonthlyReportService {

    private final AttendanceRepository attendanceRepository;
    private final CoursesRepository coursesRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final StudentRepository studentRepository;

    /**
     * Generate monthly fee records (manual or scheduled trigger)
     */
    @Transactional
    public ResponseEntity<Object> generateMonthlyFees(int year, int month) {
        List<Attendance> attendances = attendanceRepository.findAll();

        Map<String, List<Attendance>> groupedByStudent = attendances.stream()
                .filter(a -> a.isPresent() &&
                        a.getSectionKey().getDate().getYear() == year &&
                        a.getSectionKey().getDate().getMonthValue() == month)
                .collect(Collectors.groupingBy(a -> a.getStudent().getStudentName()));

        if (groupedByStudent.isEmpty()) {
            return ResponseEntity.ok("No attendance found for " + month + "/" + year);
        }

        List<Map<String, Object>> reports = new ArrayList<>();

        for (var entry : groupedByStudent.entrySet()) {
            String studentName = entry.getKey();
            List<Attendance> studentAttendances = entry.getValue();

            double totalHours = 0;
            double totalFee = 0;

            for (Attendance att : studentAttendances) {
                SectionKey key = att.getSectionKey();
                long minutes = ChronoUnit.MINUTES.between(key.getTimeFrom(), key.getTimeTo());
                double hours = minutes / 60.0;
                totalHours += hours;

                Courses course = coursesRepository.findById(key.getCourseName()).orElse(null);
                if (course != null) {
                    double rate = course.getRatePerHour();
                    totalFee += hours * rate;
                }
            }

            Student student = studentRepository.findById(studentName.toLowerCase()).orElse(null);
            if (student == null) continue;

            // Create or update fee record
            StudentFee fee = studentFeeRepository.findByStudentAndYearAndMonth(student, year, month)
                    .orElse(new StudentFee());
            fee.setStudent(student);
            fee.setYear(year);
            fee.setMonth(month);
            fee.setTotalFee(totalFee);
            fee.setDiscount(Optional.ofNullable(fee.getDiscount()).orElse(0.0));
            fee.setPenalty(Optional.ofNullable(fee.getPenalty()).orElse(0.0));
            fee.setFinalAmount(totalFee - fee.getDiscount() + fee.getPenalty());
            fee.setPaid(Optional.ofNullable(fee.isPaid()).orElse(false)); // ✅ FIXED
            studentFeeRepository.save(fee);

            Map<String, Object> report = new LinkedHashMap<>();
            report.put("studentName", studentName);
            report.put("month", month);
            report.put("year", year);
            report.put("totalClassesAttended", studentAttendances.size());
            report.put("totalHoursStudied", String.format("%.2f", totalHours));
            report.put("totalFee", totalFee);
            report.put("finalAmount", fee.getFinalAmount());
            report.put("paid", fee.isPaid()); // ✅ FIXED
            reports.add(report);
        }

        return ResponseEntity.ok(reports);
    }

    /**
     * Admin adjustments: discounts, penalties, or mark as paid
     */
    @Transactional
    public ResponseEntity<String> adjustFee(String studentName, int year, int month,
                                            Double discount, Double penalty,
                                            Boolean markPaid, String remarks) {
        Student student = studentRepository.findById(studentName.toLowerCase()).orElse(null);
        if (student == null) return ResponseEntity.badRequest().body("Student not found.");

        StudentFee fee = studentFeeRepository.findByStudentAndYearAndMonth(student, year, month)
                .orElse(null);
        if (fee == null) return ResponseEntity.badRequest().body("Fee record not found for this month.");

        if (discount != null) fee.setDiscount(discount);
        if (penalty != null) fee.setPenalty(penalty);
        if (markPaid != null && markPaid) {
            fee.setPaid(true);
            fee.setPaymentDate(LocalDate.now());
        }
        if (remarks != null) fee.setRemarks(remarks);

        fee.setFinalAmount(fee.getTotalFee() - fee.getDiscount() + fee.getPenalty());
        studentFeeRepository.save(fee);
        return ResponseEntity.ok("✅ Fee updated successfully for " + studentName);
    }


    /**
     * 3️⃣ Get fee status summary for all students (dashboard view)
     */
    public ResponseEntity<Object> getMonthlyFeeStatus(int year, int month) {
        List<StudentFee> fees = studentFeeRepository.findAll()
                .stream()
                .filter(f -> f.getYear() == year && f.getMonth() == month)
                .toList();

        if (fees.isEmpty()) {
            return ResponseEntity.ok("No fee records found for " + month + "/" + year);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (StudentFee fee : fees) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("studentName", fee.getStudent().getStudentName());
            m.put("month", fee.getMonth());
            m.put("year", fee.getYear());
            m.put("totalFee", fee.getTotalFee());
            m.put("discount", fee.getDiscount());
            m.put("penalty", fee.getPenalty());
            m.put("finalAmount", fee.getFinalAmount());
            m.put("paid", fee.isPaid());
            m.put("paymentDate", fee.getPaymentDate());
            m.put("remarks", fee.getRemarks());
            result.add(m);
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 4️⃣ Get full fee + attendance details for one student
     */
    public ResponseEntity<Object> getStudentFeeDetails(String name, int year, int month) {
        Student student = studentRepository.findById(name.toLowerCase()).orElse(null);
        if (student == null) {
            return ResponseEntity.badRequest().body("Student not found: " + name);
        }

        Optional<StudentFee> feeOpt = studentFeeRepository.findByStudentAndYearAndMonth(student, year, month);
        if (feeOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("No fee record found for " + name + " in " + month + "/" + year);
        }

        StudentFee fee = feeOpt.get();

        List<Attendance> attendances = attendanceRepository.findAll()
                .stream()
                .filter(a -> a.getStudent().getStudentName().equalsIgnoreCase(name))
                .filter(a -> a.getSectionKey().getDate().getYear() == year)
                .filter(a -> a.getSectionKey().getDate().getMonthValue() == month)
                .toList();

        double totalHours = 0;
        for (Attendance att : attendances) {
            SectionKey key = att.getSectionKey();
            long minutes = java.time.temporal.ChronoUnit.MINUTES.between(key.getTimeFrom(), key.getTimeTo());
            totalHours += minutes / 60.0;
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("studentName", student.getStudentName());
        details.put("month", month);
        details.put("year", year);
        details.put("totalClassesAttended", attendances.size());
        details.put("totalHoursStudied", String.format("%.2f", totalHours));
        details.put("totalFee", fee.getTotalFee());
        details.put("discount", fee.getDiscount());
        details.put("penalty", fee.getPenalty());
        details.put("finalAmount", fee.getFinalAmount());
        details.put("paid", fee.isPaid());
        details.put("paymentDate", fee.getPaymentDate());
        details.put("remarks", fee.getRemarks());

        return ResponseEntity.ok(details);
    }
}
