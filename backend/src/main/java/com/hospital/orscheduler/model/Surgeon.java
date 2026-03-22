package com.hospital.orscheduler.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Surgeon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long surgeonId;

    private String name;
    private String specialty;
    private int experienceYears;
    private LocalTime shiftStart;
    private LocalTime shiftEnd;

    @ElementCollection
    private Set<LocalDate> leaveDates;
}
