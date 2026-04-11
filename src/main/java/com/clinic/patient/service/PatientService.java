package com.clinic.patient.service;

import com.clinic.exception.DuplicateDocumentException;
import com.clinic.exception.PatientNotFoundException;
import com.clinic.patient.dto.request.PatientRegisterRequest;
import com.clinic.patient.dto.response.PatientProfileResponse;
import com.clinic.patient.dto.response.PatientResponse;
import com.clinic.patient.entity.Patient;
import com.clinic.patient.repository.PatientRepository;
import com.clinic.util.Constants;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientResponse register(PatientRegisterRequest request) {
        if (patientRepository.existsByDocument(request.getDocument())) {
            throw new DuplicateDocumentException(Constants.PATIENT_ALREADY_EXISTS);
        }

        Patient patient = Patient.builder()
                .id(UUID.randomUUID().toString())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .documentType(request.getDocumentType())
                .document(request.getDocument())
                .email(request.getEmail())
                .phone(request.getPhone())
                .birthDate(request.getBirthDate())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        patientRepository.save(patient);

        return toPatientResponse(patient);
    }

    public PatientProfileResponse getProfile(String patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(Constants.PATIENT_NOT_FOUND));

        return PatientProfileResponse.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .documentType(patient.getDocumentType())
                .document(patient.getDocument())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .birthDate(patient.getBirthDate())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }

    public boolean existsById(String patientId) {
        return patientRepository.findById(patientId).isPresent();
    }

    public boolean existsByEmail(String email) {
        return patientRepository.existsByEmail(email);
    }

    public Patient getPatientEntity(String patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(Constants.PATIENT_NOT_FOUND));
    }

    public Patient getPatientByEmail(String email) {
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(Constants.PATIENT_NOT_FOUND));
    }

    public PatientProfileResponse getProfileByEmail(String email) {
        Patient patient = getPatientByEmail(email);
        return PatientProfileResponse.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .documentType(patient.getDocumentType())
                .document(patient.getDocument())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .birthDate(patient.getBirthDate())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }

    private PatientResponse toPatientResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .documentType(patient.getDocumentType())
                .document(patient.getDocument())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .birthDate(patient.getBirthDate())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
}
