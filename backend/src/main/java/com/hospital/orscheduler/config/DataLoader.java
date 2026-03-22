package com.hospital.orscheduler.config;

import com.hospital.orscheduler.model.*;
import com.hospital.orscheduler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataLoader {

    private final OperatingRoomRepository operatingRoomRepository;
    private final SurgeonRepository surgeonRepository;
    private final StaffRepository staffRepository;
    private final EquipmentRepository equipmentRepository;
    private final SurgeryCaseRepository surgeryCaseRepository;

    @Bean
    public CommandLineRunner loadData() {
        return args -> {
            operatingRoomRepository.saveAll(List.of(
                    OperatingRoom.builder().specialtySupported("cardiac").workingHoursStart(LocalTime.of(7,0)).workingHoursEnd(LocalTime.of(19,0)).build(),
                    OperatingRoom.builder().specialtySupported("neuro").workingHoursStart(LocalTime.of(7,0)).workingHoursEnd(LocalTime.of(19,0)).build(),
                    OperatingRoom.builder().specialtySupported("ortho").workingHoursStart(LocalTime.of(7,0)).workingHoursEnd(LocalTime.of(19,0)).build(),
                    OperatingRoom.builder().specialtySupported("general").workingHoursStart(LocalTime.of(7,0)).workingHoursEnd(LocalTime.of(19,0)).build(),
                    OperatingRoom.builder().specialtySupported("general").workingHoursStart(LocalTime.of(7,0)).workingHoursEnd(LocalTime.of(19,0)).build()
            ));

            for (int i = 1; i <= 12; i++) {
                surgeonRepository.save(Surgeon.builder()
                        .name("Surgeon " + i)
                        .specialty(i % 4 == 0 ? "general" : i % 4 == 1 ? "cardiac" : i % 4 == 2 ? "neuro" : "ortho")
                        .experienceYears(3 + i)
                        .shiftStart(LocalTime.of(7,0)).shiftEnd(LocalTime.of(17,0))
                        .leaveDates(Set.of(LocalDate.now().plusDays(i%10)))
                        .build());
            }

            for (int i = 1; i <= 20; i++) {
                staffRepository.save(Staff.builder()
                        .role(i % 3 == 0 ? "nurse" : i % 3 == 1 ? "anesthesiologist" : "technician")
                        .availabilitySchedule(List.of("MON-07:00-19:00", "TUE-07:00-19:00"))
                        .build());
            }

            equipmentRepository.saveAll(List.of(
                    Equipment.builder().equipmentType("ventilator").availabilityStatus("available").quantity(5).build(),
                    Equipment.builder().equipmentType("xray").availabilityStatus("available").quantity(3).build(),
                    Equipment.builder().equipmentType("defibrillator").availabilityStatus("available").quantity(2).build()
            ));

            for (int i = 1; i <= 50; i++) {
                surgeryCaseRepository.save(SurgeryCase.builder()
                        .patientName("Patient " + i)
                        .procedureType(i % 4 == 1 ? "cardiac" : i % 4 == 2 ? "neuro" : i % 4 == 3 ? "ortho" : "general")
                        .priority(i % 7 == 0 ? "emergency" : i % 5 == 0 ? "urgent" : "elective")
                        .surgeonId((long) ((i % 12) + 1))
                        .patientAge(30 + i)
                        .comorbidities(i % 3 == 0 ? "hypertension" : "none")
                        .complexityLevel(1 + (i % 5))
                        .plannedDate(LocalDate.now().plusDays(i % 10))
                        .estimatedDurationMinutes(90 + (i % 60))
                        .durationStdDev(20)
                        .overrunProbability(0.2)
                        .build());
            }
        };
    }
}
