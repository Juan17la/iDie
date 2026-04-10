package com.clinic.prescription.repository;

import com.clinic.prescription.entity.Prescription;
import com.clinic.prescription.entity.PrescriptionStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class PrescriptionRepository {

    private final ConcurrentHashMap<String, Prescription> prescriptions = new ConcurrentHashMap<>();

    public void save(Prescription prescription) {
        prescriptions.put(prescription.getId(), prescription);
    }

    public List<Prescription> findByPatientId(String patientId) {
        return prescriptions.values().stream()
                .filter(p -> p.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }

    public List<Prescription> findActiveByPatientId(String patientId) {
        return prescriptions.values().stream()
                .filter(p -> p.getPatientId().equals(patientId))
                .filter(p -> p.getStatus() == PrescriptionStatus.ACTIVE)
                .collect(Collectors.toList());
    }
}
