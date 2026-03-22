package com.hospital.orscheduler.model;

import lombok.*;
import org.optaplanner.core.api.domain.entity.PlanningEntity;
import org.optaplanner.core.api.domain.lookup.PlanningId;
import org.optaplanner.core.api.domain.variable.PlanningVariable;

import java.time.LocalDateTime;

@PlanningEntity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurgeryAssignment {

    @PlanningId
    private Long caseId;

    private String procedureType;
    private Long surgeonId;
    private int durationMinutes;
    private String priority;

    @PlanningVariable(valueRangeProviderRefs = "operatingRoomRange")
    private OperatingRoom operatingRoom;

    @PlanningVariable(valueRangeProviderRefs = "startTimeRange")
    private Integer startMinute;

    public LocalDateTime getStartDateTime(LocalDateTime dayStart) {
        if (startMinute == null) return null;
        return dayStart.plusMinutes(startMinute);
    }

    public LocalDateTime getEndDateTime(LocalDateTime dayStart) {
        if (startMinute == null) return null;
        return dayStart.plusMinutes(startMinute + durationMinutes);
    }

    public int getEndMinute() {
        if (startMinute == null) return Integer.MAX_VALUE;
        return startMinute + durationMinutes;
    }

    public boolean isEmergency() {
        return "emergency".equalsIgnoreCase(priority);
    }
}