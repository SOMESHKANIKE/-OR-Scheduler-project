package com.hospital.orscheduler.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurgerySchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scheduleId;

    private Long caseId;
    private Long orId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @ElementCollection
    private List<Long> assignedStaff;

    @ElementCollection
    private List<Long> equipmentAllocated;
}
