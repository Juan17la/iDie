package com.clinic.schedule.repository;

import com.clinic.schedule.entity.Doctor;
import com.clinic.schedule.entity.Specialty;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class DoctorRepository {

    private final ConcurrentHashMap<String, Doctor> doctors = new ConcurrentHashMap<>();

    public void save(Doctor doctor) {
        doctors.put(doctor.getId(), doctor);
    }

    public Optional<Doctor> findById(String id) {
        return Optional.ofNullable(doctors.get(id));
    }

    public List<Doctor> findBySpecialty(Specialty specialty) {
        return doctors.values().stream()
                .filter(d -> d.getSpecialty() == specialty)
                .collect(Collectors.toList());
    }

    public List<Doctor> findAll() {
        return List.copyOf(doctors.values());
    }
}
