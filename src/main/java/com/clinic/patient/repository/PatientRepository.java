package com.clinic.patient.repository;

import com.clinic.patient.entity.Patient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PatientRepository {

    private final ConcurrentHashMap<String, Patient> patients = new ConcurrentHashMap<>();

    public void save(Patient patient) {
        patients.put(patient.getId(), patient);
    }

    public Optional<Patient> findById(String id) {
        return Optional.ofNullable(patients.get(id));
    }

    public boolean existsByDocument(String document) {
        return patients.values().stream()
                .anyMatch(p -> p.getDocument().equals(document));
    }

    public Optional<Patient> findByEmail(String email) {
        return patients.values().stream()
                .filter(p -> p.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        return patients.values().stream()
                .anyMatch(p -> p.getEmail().equalsIgnoreCase(email));
    }

    public List<Patient> findAll() {
        return List.copyOf(patients.values());
    }
}
