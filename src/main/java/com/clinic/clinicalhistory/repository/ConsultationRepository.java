package com.clinic.clinicalhistory.repository;

import com.clinic.clinicalhistory.entity.Consultation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class ConsultationRepository {

    private final ConcurrentHashMap<String, Consultation> consultations = new ConcurrentHashMap<>();

    public void save(Consultation consultation) {
        consultations.put(consultation.getId(), consultation);
    }

    public List<Consultation> findByPatientId(String patientId) {
        return consultations.values().stream()
                .filter(c -> c.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }
}
