package com.hospital.orscheduler.repository;

import com.hospital.orscheduler.model.Surgeon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurgeonRepository extends JpaRepository<Surgeon, Long> {
}
