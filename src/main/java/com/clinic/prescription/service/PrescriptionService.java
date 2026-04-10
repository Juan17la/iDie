package com.clinic.prescription.service;

import com.clinic.prescription.dto.request.CreatePrescriptionRequest;
import com.clinic.prescription.dto.request.MedicationRequest;
import com.clinic.prescription.dto.response.MedicationResponse;
import com.clinic.prescription.dto.response.PrescriptionResponse;
import com.clinic.prescription.entity.Medication;
import com.clinic.prescription.entity.Prescription;
import com.clinic.prescription.entity.PrescriptionStatus;
import com.clinic.prescription.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    public PrescriptionResponse createPrescription(CreatePrescriptionRequest request, List<String> allergyWarnings) {
        List<Medication> medications = request.getMedications().stream()
                .map(this::toMedication)
                .collect(Collectors.toList());

        String maxDuration = request.getMedications().stream()
                .map(MedicationRequest::getDuration)
                .findFirst()
                .orElse("N/A");

        Prescription prescription = Prescription.builder()
                .id(UUID.randomUUID().toString())
                .patientId(request.getPatientId())
                .medications(medications)
                .prescriptionDate(LocalDateTime.now())
                .duration(maxDuration)
                .status(PrescriptionStatus.ACTIVE)
                .build();

        prescriptionRepository.save(prescription);

        return toPrescriptionResponse(prescription, allergyWarnings);
    }

    public List<PrescriptionResponse> getActivePrescriptions(String patientId) {
        return prescriptionRepository.findActiveByPatientId(patientId).stream()
                .map(p -> toPrescriptionResponse(p, List.of()))
                .collect(Collectors.toList());
    }

    public List<PrescriptionResponse> getAllPrescriptions(String patientId) {
        return prescriptionRepository.findByPatientId(patientId).stream()
                .map(p -> toPrescriptionResponse(p, List.of()))
                .collect(Collectors.toList());
    }

    private Medication toMedication(MedicationRequest request) {
        return Medication.builder()
                .name(request.getName())
                .dosage(request.getDosage())
                .frequency(request.getFrequency())
                .duration(request.getDuration())
                .build();
    }

    private PrescriptionResponse toPrescriptionResponse(Prescription prescription, List<String> allergyWarnings) {
        List<MedicationResponse> medicationResponses = prescription.getMedications().stream()
                .map(m -> MedicationResponse.builder()
                        .name(m.getName())
                        .dosage(m.getDosage())
                        .frequency(m.getFrequency())
                        .duration(m.getDuration())
                        .build())
                .collect(Collectors.toList());

        return PrescriptionResponse.builder()
                .id(prescription.getId())
                .patientId(prescription.getPatientId())
                .medications(medicationResponses)
                .prescriptionDate(prescription.getPrescriptionDate())
                .duration(prescription.getDuration())
                .status(prescription.getStatus().name())
                .allergyWarnings(allergyWarnings)
                .build();
    }
}
