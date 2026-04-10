package com.clinic.schedule.repository;

import com.clinic.schedule.entity.Appointment;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class AppointmentRepository {

    private final ConcurrentHashMap<String, Appointment> appointments = new ConcurrentHashMap<>();

    public void save(Appointment appointment) {
        appointments.put(appointment.getId(), appointment);
    }

    public Optional<Appointment> findById(String id) {
        return Optional.ofNullable(appointments.get(id));
    }

    public List<Appointment> findByPatientId(String patientId) {
        return appointments.values().stream()
                .filter(a -> a.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }

    public List<Appointment> findAll() {
        return List.copyOf(appointments.values());
    }
}
