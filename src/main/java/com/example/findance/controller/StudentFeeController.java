package com.example.findance.controller;

import com.example.findance.service.impl.StudentMonthlyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fees")
@RequiredArgsConstructor
public class StudentFeeController {

    private final StudentMonthlyReportService feeService;

    // ---------- 1️⃣ Generate Monthly Fees ----------
    @PostMapping("/generate")
    public ResponseEntity<Object> generateMonthlyFees(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return feeService.generateMonthlyFees(year, month);
    }

    // ---------- 2️⃣ Adjust Fee ----------
    @PutMapping("/adjust")
    public ResponseEntity<String> adjustFee(
            @RequestParam String studentName,
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) Double discount,
            @RequestParam(required = false) Double penalty,
            @RequestParam(required = false) Boolean paid,
            @RequestParam(required = false) String remarks
    ) {
        return feeService.adjustFee(studentName, year, month, discount, penalty, paid, remarks);
    }

    // ---------- 3️⃣ View Fee Status (All Students for a Month) ----------
    @GetMapping("/status")
    public ResponseEntity<Object> getMonthlyFeeStatus(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return feeService.getMonthlyFeeStatus(year, month);
    }

    // ---------- 4️⃣ View Individual Student Fee Details ----------
    @GetMapping("/student")
    public ResponseEntity<Object> getStudentFeeDetails(
            @RequestParam String name,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return feeService.getStudentFeeDetails(name, year, month);
    }
}
