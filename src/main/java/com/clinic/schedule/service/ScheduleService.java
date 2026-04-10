package com.clinic.schedule.service;

import com.clinic.exception.AppointmentNotFoundException;
import com.clinic.exception.NoAvailableDoctorException;
import com.clinic.schedule.dto.response.CancelAppointmentResponse;
import com.clinic.schedule.dto.response.DoctorResponse;
import com.clinic.schedule.dto.response.ScheduleAppointmentResponse;
import com.clinic.schedule.entity.Appointment;
import com.clinic.schedule.entity.AppointmentStatus;
import com.clinic.schedule.entity.Doctor;
import com.clinic.schedule.entity.Specialty;
import com.clinic.schedule.repository.AppointmentRepository;
import com.clinic.schedule.repository.DoctorRepository;
import com.clinic.util.Constants;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public ScheduleService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public ScheduleAppointmentResponse scheduleAppointment(String patientId, String specialty, LocalDateTime date) {
        Specialty specialtyEnum = Specialty.valueOf(specialty.toUpperCase());
        List<Doctor> doctors = doctorRepository.findBySpecialty(specialtyEnum);

        Doctor availableDoctor = doctors.stream()
                .filter(d -> d.getAvailableSlots().contains(date))
                .findFirst()
                .orElseThrow(() -> new NoAvailableDoctorException(Constants.NO_AVAILABLE_DOCTORS));

        availableDoctor.getAvailableSlots().remove(date);
        doctorRepository.save(availableDoctor);

        Appointment appointment = Appointment.builder()
                .id(UUID.randomUUID().toString())
                .patientId(patientId)
                .doctorId(availableDoctor.getId())
                .appointmentDate(date)
                .status(AppointmentStatus.SCHEDULED)
                .createdAt(LocalDateTime.now())
                .build();

        appointmentRepository.save(appointment);

        String reminder = Constants.REMINDER_PREFIX
                + date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                + Constants.REMINDER_SUFFIX;

        return ScheduleAppointmentResponse.builder()
                .appointmentId(appointment.getId())
                .patientId(patientId)
                .doctorId(availableDoctor.getId())
                .doctorName(availableDoctor.getName())
                .specialty(specialty)
                .appointmentDate(date)
                .status(AppointmentStatus.SCHEDULED.name())
                .reminder(reminder)
                .build();
    }

    public CancelAppointmentResponse cancelAppointment(String appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(Constants.APPOINTMENT_NOT_FOUND));

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        doctorRepository.findById(appointment.getDoctorId()).ifPresent(doctor -> {
            doctor.getAvailableSlots().add(appointment.getAppointmentDate());
            doctorRepository.save(doctor);
        });

        return CancelAppointmentResponse.builder()
                .appointmentId(appointmentId)
                .status(AppointmentStatus.CANCELLED.name())
                .build();
    }

    public List<DoctorResponse> getDoctorsBySpecialty(String specialty) {
        Specialty specialtyEnum = Specialty.valueOf(specialty.toUpperCase());
        List<Doctor> doctors = doctorRepository.findBySpecialty(specialtyEnum);

        return doctors.stream()
                .map(this::toDoctorResponse)
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByPatientId(String patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    private DoctorResponse toDoctorResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .specialty(doctor.getSpecialty().name())
                .availableSlots(doctor.getAvailableSlots())
                .build();
    }
}
