package com.clinic.laboratory.repository;

import com.clinic.laboratory.entity.LabTest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class LabTestRepository {

    private final ConcurrentHashMap<String, LabTest> labTests = new ConcurrentHashMap<>();

    public void save(LabTest labTest) {
        labTests.put(labTest.getId(), labTest);
    }

    public Optional<LabTest> findByName(String name) {
        return labTests.values().stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}
