package com.clinic.config;

import com.clinic.auth.entity.User;
import com.clinic.auth.repository.UserRepository;
import com.clinic.laboratory.entity.LabTest;
import com.clinic.laboratory.entity.TestType;
import com.clinic.laboratory.repository.LabTestRepository;
import com.clinic.patient.entity.Patient;
import com.clinic.patient.repository.PatientRepository;
import com.clinic.schedule.entity.Doctor;
import com.clinic.schedule.entity.Specialty;
import com.clinic.schedule.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final LabTestRepository labTestRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;

    public DataInitializer(DoctorRepository doctorRepository,
                           LabTestRepository labTestRepository,
                           UserRepository userRepository,
                           PatientRepository patientRepository) {
        this.doctorRepository = doctorRepository;
        this.labTestRepository = labTestRepository;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
    }

    @Override
    public void run(String... args) {
        initializeDoctors();
        initializeLabTests();
        initializeUsers();
        initializeTestPatients();
    }

    private void initializeDoctors() {
        List<Doctor> doctors = List.of(
                createDoctor("Dr. James Wilson", Specialty.CARDIOLOGY),
                createDoctor("Dr. Sarah Johnson", Specialty.DERMATOLOGY),
                createDoctor("Dr. Michael Brown", Specialty.PEDIATRICS),
                createDoctor("Dr. Emily Davis", Specialty.NEUROLOGY),
                createDoctor("Dr. Robert Martinez", Specialty.OPHTHALMOLOGY)
        );
        doctors.forEach(doctorRepository::save);
    }

    private Doctor createDoctor(String name, Specialty specialty) {
        List<LocalDateTime> slots = generateAvailableSlots();
        return Doctor.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .specialty(specialty)
                .availableSlots(slots)
                .build();
    }

    private List<LocalDateTime> generateAvailableSlots() {
        List<LocalDateTime> slots = new ArrayList<>();
        LocalDate startDate = LocalDate.now();

        for (int dayOffset = 0; dayOffset < 30; dayOffset++) {
            LocalDate date = startDate.plusDays(dayOffset);
            if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }

            LocalTime[] morningSlots = {
                    LocalTime.of(8, 0), LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0)
            };
            LocalTime[] afternoonSlots = {
                    LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0)
            };

            for (LocalTime time : morningSlots) {
                slots.add(LocalDateTime.of(date, time));
            }
            for (LocalTime time : afternoonSlots) {
                slots.add(LocalDateTime.of(date, time));
            }
        }
        return slots;
    }

    private void initializeLabTests() {
        List<LabTest> tests = List.of(
                LabTest.builder()
                        .id(UUID.randomUUID().toString())
                        .name(TestType.COMPLETE_BLOOD_COUNT.name())
                        .referenceMinValue(4.5)
                        .referenceMaxValue(11.0)
                        .build(),
                LabTest.builder()
                        .id(UUID.randomUUID().toString())
                        .name(TestType.GLUCOSE.name())
                        .referenceMinValue(70.0)
                        .referenceMaxValue(100.0)
                        .build(),
                LabTest.builder()
                        .id(UUID.randomUUID().toString())
                        .name(TestType.LIPID_PROFILE.name())
                        .referenceMinValue(0.0)
                        .referenceMaxValue(200.0)
                        .build()
        );
        tests.forEach(labTestRepository::save);
    }

    private void initializeUsers() {
        User admin = User.builder()
                .id(UUID.randomUUID().toString())
                .email("admin@clinic.com")
                .passwordHash("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918")
                .role("ADMIN")
                .createdAt(LocalDateTime.now())
                .build();

        User doctor = User.builder()
                .id(UUID.randomUUID().toString())
                .email("doctor@clinic.com")
                .passwordHash("2c2aa97bf6e4490e780a4580e24e91395c4ca082e3ede7e3cc1e0d58e382faba")
                .role("DOCTOR")
                .createdAt(LocalDateTime.now())
                .build();

        User receptionist = User.builder()
                .id(UUID.randomUUID().toString())
                .email("receptionist@clinic.com")
                .passwordHash("a63417277b1c60b54e8b3e55ec67bbd05e52690c1ce6e799ec6607c6afb3c711")
                .role("RECEPTIONIST")
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(admin);
        userRepository.save(doctor);
        userRepository.save(receptionist);
    }

    private void initializeTestPatients() {
        List<Patient> patients = List.of(
                Patient.builder()
                        .id(UUID.randomUUID().toString())
                        .firstName("John")
                        .lastName("Doe")
                        .documentType("DNI")
                        .document("12345678")
                        .email("john.doe@email.com")
                        .phone("+1234567890")
                        .birthDate(LocalDate.of(1990, 5, 15))
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build(),
                Patient.builder()
                        .id(UUID.randomUUID().toString())
                        .firstName("Jane")
                        .lastName("Smith")
                        .documentType("DNI")
                        .document("87654321")
                        .email("jane.smith@email.com")
                        .phone("+0987654321")
                        .birthDate(LocalDate.of(1985, 8, 22))
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build(),
                Patient.builder()
                        .id(UUID.randomUUID().toString())
                        .firstName("Carlos")
                        .lastName("Garcia")
                        .documentType("PASSPORT")
                        .document("AB123456")
                        .email("carlos.garcia@email.com")
                        .phone("+1122334455")
                        .birthDate(LocalDate.of(2000, 1, 10))
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build()
        );
        patients.forEach(patientRepository::save);
    }
}
