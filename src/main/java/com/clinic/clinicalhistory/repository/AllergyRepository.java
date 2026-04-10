package com.clinic.clinicalhistory.repository;

import com.clinic.clinicalhistory.entity.Allergy;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class AllergyRepository {

    private final ConcurrentHashMap<String, Allergy> allergies = new ConcurrentHashMap<>();

    public void save(Allergy allergy) {
        allergies.put(allergy.getId(), allergy);
    }

    public List<Allergy> findByPatientId(String patientId) {
        return allergies.values().stream()
                .filter(a -> a.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }
}
