package com.hospital.orscheduler.service;

import com.hospital.orscheduler.model.SurgeryCase;
import com.hospital.orscheduler.model.SurgerySchedule;
import com.hospital.orscheduler.repository.SurgeryCaseRepository;
import com.hospital.orscheduler.repository.SurgeryScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmergencyRescheduleService {

    private final SurgeryScheduleRepository scheduleRepository;
    private final SurgeryCaseRepository caseRepository;
    private final OptimizationService optimizationService;

    public SurgerySchedule insertEmergencyCase(SurgeryCase emergencyCase) {
        emergencyCase.setPriority("emergency");
        caseRepository.save(emergencyCase);

        LocalDate date = emergencyCase.getPlannedDate();
        List<SurgerySchedule> schedules = scheduleRepository.findAll().stream()
                .filter(s -> s.getStartTime().toLocalDate().equals(date))
                .sorted(Comparator.comparing(SurgerySchedule::getStartTime))
                .toList();

        // Re-optimize for the same day, emergency has been persisted.
        optimizationService.optimizeDay(date);
        return scheduleRepository.findAll().stream()
                .filter(schedule -> java.util.Objects.equals(schedule.getCaseId(), emergencyCase.getCaseId()))
                .findFirst().orElse(null);
    }
}
