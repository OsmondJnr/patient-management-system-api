package com.hospital.patient_service.service;

import com.hospital.patient_service.dto.PatientRequestDTO;
import com.hospital.patient_service.dto.PatientResponseDTO;
import com.hospital.patient_service.entity.Patient;
import com.hospital.patient_service.entity.Patient.PatientStatus;
import com.hospital.patient_service.exception.PatientNotFoundException;
import com.hospital.patient_service.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {

    private final PatientRepository patientRepository;

    @Transactional
    public PatientResponseDTO createPatient(PatientRequestDTO request) {
        log.info("Creating patient with email: {}", request.getEmail());

        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                "Patient with email " + request.getEmail() + " already exists"
            );
        }

        Patient patient = Patient.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .address(request.getAddress())
                .build();

        Patient saved = patientRepository.save(patient);
        log.info("Patient created with id: {}", saved.getId());
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public PatientResponseDTO getPatient(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));
        return toDTO(patient);
    }

    @Transactional(readOnly = true)
    public Page<PatientResponseDTO> getAllPatients(Pageable pageable) {
        return patientRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<PatientResponseDTO> searchByName(String name, Pageable pageable) {
        return patientRepository
                .findByNameContainingIgnoreCase(name, pageable)
                .map(this::toDTO);
    }

    @Transactional
    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        // If email is changing, make sure the new one isn't taken
        if (!patient.getEmail().equals(request.getEmail())
                && patientRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                "Email " + request.getEmail() + " is already in use"
            );
        }

        patient.setName(request.getName());
        patient.setEmail(request.getEmail());
        patient.setPhone(request.getPhone());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setAddress(request.getAddress());

        return toDTO(patientRepository.save(patient));
    }

    @Transactional
    public void deletePatient(UUID id) {
        if (!patientRepository.existsById(id)) {
            throw new PatientNotFoundException(id);
        }
        patientRepository.deleteById(id);
        log.info("Patient deleted with id: {}", id);
    }

    @Transactional
    public PatientResponseDTO updateStatus(UUID id, PatientStatus status) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));
        patient.setStatus(status);
        return toDTO(patientRepository.save(patient));
    }

    // Private mapper — converts entity to DTO
    private PatientResponseDTO toDTO(Patient patient) {
        return PatientResponseDTO.builder()
                .id(patient.getId())
                .name(patient.getName())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .dateOfBirth(patient.getDateOfBirth())
                .address(patient.getAddress())
                .status(patient.getStatus())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
}