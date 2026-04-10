package com.clinic.laboratory.repository;

import com.clinic.laboratory.entity.LabResult;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class LabResultRepository {

    private final ConcurrentHashMap<String, LabResult> labResults = new ConcurrentHashMap<>();

    public void save(LabResult labResult) {
        labResults.put(labResult.getId(), labResult);
    }

    public List<LabResult> findByPatientId(String patientId) {
        return labResults.values().stream()
                .filter(r -> r.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }
}
