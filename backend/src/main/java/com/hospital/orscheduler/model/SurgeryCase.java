package com.hospital.orscheduler.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurgeryCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caseId;

    private String patientName;
    private String procedureType;
    private String priority;

    private Long surgeonId;

    private int patientAge;
    private String comorbidities;
    private int complexityLevel;
    private LocalDate plannedDate;

    private double estimatedDurationMinutes;
    private double durationStdDev;
    private double overrunProbability;
}
