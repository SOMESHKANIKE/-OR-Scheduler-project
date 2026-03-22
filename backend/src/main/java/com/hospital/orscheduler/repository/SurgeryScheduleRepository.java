package com.hospital.orscheduler.repository;

import com.hospital.orscheduler.model.SurgerySchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurgeryScheduleRepository extends JpaRepository<SurgerySchedule, Long> {
}
