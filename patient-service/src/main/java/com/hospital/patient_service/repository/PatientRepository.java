package com.hospital.patient_service.repository;


import com.hospital.patient_service.entity.Patient;
import com.hospital.patient_service.entity.Patient.PatientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<Patient> findByStatus(PatientStatus status, Pageable pageable);

    Page<Patient> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
