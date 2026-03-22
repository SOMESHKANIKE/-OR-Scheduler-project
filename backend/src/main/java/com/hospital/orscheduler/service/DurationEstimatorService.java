package com.hospital.orscheduler.service;

import com.hospital.orscheduler.model.SurgeryCase;
import com.hospital.orscheduler.repository.SurgeryCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DurationEstimatorService {

    private final SurgeryCaseRepository surgeryCaseRepository;

    public SurgeryCase estimateDuration(SurgeryCase surgeryCase) {
        List<SurgeryCase> history = surgeryCaseRepository.findAll();

        String procType = surgeryCase.getProcedureType();
        if (procType == null || procType.isBlank()) {
            procType = "general";
            surgeryCase.setProcedureType(procType);
        }
        final String procedureTypeFilter = procType;

        Map<String, List<SurgeryCase>> grouped = history.stream()
                .filter(c -> c.getProcedureType() != null && c.getProcedureType().equalsIgnoreCase(procedureTypeFilter))
                .collect(Collectors.groupingBy(SurgeryCase::getProcedureType));

        double mean = 90.0;
        double std = 20.0;
        double overrunProb = 0.25;

        if (!grouped.isEmpty()) {
            var list = grouped.get(procType);
            if (list != null && !list.isEmpty()) {
                double computedMean = list.stream().mapToDouble(SurgeryCase::getEstimatedDurationMinutes).average().orElse(mean);
                double computedStd = Math.sqrt(list.stream().mapToDouble(c -> Math.pow(c.getEstimatedDurationMinutes() - computedMean, 2)).average().orElse(20.0));
                mean = computedMean;
                std = computedStd;
                overrunProb = Math.min(1.0, std / Math.max(1, mean));
            }
        }

        Long surgeonId = surgeryCase.getSurgeonId();
        int surgeonFactor = surgeonId != null ? (int) (surgeonId % 5) : 0;
        double experienceFactor = Math.max(0.8, Math.min(1.2, 1.0 - surgeryCase.getComplexityLevel() * 0.03 + surgeonFactor * 0.02));
        double ageFactor = 1.0 + (surgeryCase.getPatientAge() - 50) * 0.005;

        surgeryCase.setEstimatedDurationMinutes(Math.max(30, mean * experienceFactor * ageFactor));
        surgeryCase.setDurationStdDev(std);
        surgeryCase.setOverrunProbability(overrunProb);

        return surgeryCaseRepository.save(surgeryCase);
    }
}
