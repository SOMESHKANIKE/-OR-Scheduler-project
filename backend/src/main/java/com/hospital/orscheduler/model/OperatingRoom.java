package com.hospital.orscheduler.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperatingRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roomId;

    private String specialtySupported;
    private LocalTime workingHoursStart;
    private LocalTime workingHoursEnd;
}
