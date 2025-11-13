package com.example.findance.scheduler;

import com.example.findance.service.impl.StudentMonthlyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class FeeGenerationScheduler {

    private final StudentMonthlyReportService studentMonthlyReportService;

    /**
     * Runs automatically on the 1st of every month at 01:00 AM.
     * It generates fees for the *previous month*.
     */
    @Scheduled(cron = "0 0 1 1 * ?")
    public void autoGenerateLastMonthFees() {
        YearMonth now = YearMonth.now();
        YearMonth previousMonth = now.minusMonths(1);
        int year = previousMonth.getYear();
        int month = previousMonth.getMonthValue();

        System.out.println("⚙️ Running monthly fee generation for: " + month + "/" + year);
        studentMonthlyReportService.generateMonthlyFees(year, month);
        System.out.println("✅ Fee generation completed for " + month + "/" + year);
    }
}
