package com.hospital.orscheduler.repository;

import com.hospital.orscheduler.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
}
