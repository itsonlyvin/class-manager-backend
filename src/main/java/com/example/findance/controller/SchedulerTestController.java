package com.example.findance.controller;

import com.example.findance.scheduler.SectionRepeatScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test-scheduler")
@RequiredArgsConstructor
public class SchedulerTestController {

    private final SectionRepeatScheduler sectionRepeatScheduler;

    @PostMapping("/run")
    public ResponseEntity<String> runSchedulerNow() {
        sectionRepeatScheduler.generateNextMonthRepeatedSections();
        return ResponseEntity.ok("✅ Scheduler executed manually!");
    }
}
