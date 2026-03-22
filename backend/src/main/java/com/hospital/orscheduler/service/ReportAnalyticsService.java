package com.hospital.orscheduler.service;

import com.hospital.orscheduler.model.SurgerySchedule;
import com.hospital.orscheduler.repository.SurgeryScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportAnalyticsService {

    private final SurgeryScheduleRepository scheduleRepository;

    public Map<String, Object> analyticsForDate(LocalDate date) {
        List<SurgerySchedule> schedules = scheduleRepository.findAll().stream()
                .filter(s -> s.getStartTime().toLocalDate().equals(date))
                .toList();

        long totalOr = schedules.stream().map(SurgerySchedule::getOrId).distinct().count();
        double totalMinutes = schedules.stream().mapToDouble(s -> java.time.Duration.between(s.getStartTime(), s.getEndTime()).toMinutes()).sum();
        double utilization = totalOr > 0 ? (totalMinutes / (totalOr * 8 * 60)) * 100.0 : 0.0;

        Map<String, Object> out = new HashMap<>();
        out.put("orUtilizationRate", utilization);
        out.put("scheduledCases", schedules.size());
        out.put("totalSurgeryMinutes", totalMinutes);

        return out;
    }
}
