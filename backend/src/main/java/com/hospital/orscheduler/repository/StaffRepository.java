package com.hospital.orscheduler.repository;

import com.hospital.orscheduler.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffRepository extends JpaRepository<Staff, Long> {
}
