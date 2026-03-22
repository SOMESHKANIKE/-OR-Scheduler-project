package com.hospital.orscheduler.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long staffId;

    private String role;

    @ElementCollection
    private List<String> availabilitySchedule; // e.g. ["MON-08:00-16:00", ...]
}
