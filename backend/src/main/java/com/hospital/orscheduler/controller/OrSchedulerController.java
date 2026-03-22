package com.hospital.orscheduler.controller;

import com.hospital.orscheduler.model.SurgeryCase;
import com.hospital.orscheduler.model.SurgerySchedule;
import com.hospital.orscheduler.repository.SurgeryCaseRepository;
import com.hospital.orscheduler.repository.SurgeryScheduleRepository;
import com.hospital.orscheduler.service.DurationEstimatorService;
import com.hospital.orscheduler.service.EmergencyRescheduleService;
import com.hospital.orscheduler.service.OptimizationService;
import com.hospital.orscheduler.service.ReportAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class OrSchedulerController {

    private final DurationEstimatorService durationEstimatorService;
    private final OptimizationService optimizationService;
    private final EmergencyRescheduleService emergencyRescheduleService;
    private final ReportAnalyticsService reportAnalyticsService;
    private final SurgeryCaseRepository surgeryCaseRepository;
    private final SurgeryScheduleRepository surgeryScheduleRepository;

    @PostMapping("/case")
    public ResponseEntity<SurgeryCase> createCase(@RequestBody SurgeryCase surgeryCase) {
        SurgeryCase estimated = durationEstimatorService.estimateDuration(surgeryCase);
        return ResponseEntity.ok(estimated);
    }

    @PostMapping("/optimize")
    public ResponseEntity<List<SurgerySchedule>> optimize(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(optimizationService.optimizeDay(date));
    }

    @PostMapping("/emergency")
    public ResponseEntity<?> emergency(@RequestBody SurgeryCase emergencyCase) {
        SurgerySchedule schedule = emergencyRescheduleService.insertEmergencyCase(emergencyCase);
        return ResponseEntity.ok(schedule);
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> analytics(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reportAnalyticsService.analyticsForDate(date));
    }

    @PostMapping("/generate-cases")
    public ResponseEntity<String> generateCases() {
        for (int i = 1; i <= 30; i++) {
            SurgeryCase c = new SurgeryCase();
            c.setPatientName("Patient " + i);

            if (i % 3 == 0)
                c.setProcedureType("cardiac");
            else if (i % 3 == 1)
                c.setProcedureType("neuro");
            else
                c.setProcedureType("ortho");

            c.setPriority(i % 7 == 0 ? "emergency" : "elective");
            c.setPatientAge(30 + i);
            c.setComplexityLevel((i % 5) + 1);
            c.setEstimatedDurationMinutes(80 + i * 2);
            c.setDurationStdDev(20);
            c.setOverrunProbability(0.2);
            c.setPlannedDate(LocalDate.of(2026, 3, 25));
            c.setSurgeonId((long) ((i % 5) + 1));

            surgeryCaseRepository.save(c);
        }
        return ResponseEntity.ok("30 cases generated successfully");
    }

    @GetMapping("/schedule")
    public ResponseEntity<List<SurgerySchedule>> getSchedule() {
        return ResponseEntity.ok(surgeryScheduleRepository.findAll());
    }
}
