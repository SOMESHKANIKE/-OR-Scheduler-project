package com.hospital.orscheduler.repository;

import com.hospital.orscheduler.model.SurgeryCase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurgeryCaseRepository extends JpaRepository<SurgeryCase, Long> {
}
