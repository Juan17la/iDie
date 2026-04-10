package com.clinic.facade;

import com.clinic.clinicalhistory.dto.response.ClinicalHistoryResponse;
import com.clinic.clinicalhistory.service.ClinicalHistoryService;
import com.clinic.exception.PatientNotFoundException;
import com.clinic.facade.dto.CompleteHistoryResponse;
import com.clinic.laboratory.dto.response.LabResultResponse;
import com.clinic.laboratory.dto.response.RequestLabTestResponse;
import com.clinic.laboratory.service.LaboratoryService;
import com.clinic.patient.dto.response.PatientResponse;
import com.clinic.patient.entity.Patient;
import com.clinic.patient.service.PatientService;
import com.clinic.prescription.dto.request.CreatePrescriptionRequest;
import com.clinic.prescription.dto.request.MedicationRequest;
import com.clinic.prescription.dto.response.PrescriptionResponse;
import com.clinic.prescription.service.PrescriptionService;
import com.clinic.schedule.dto.response.ScheduleAppointmentResponse;
import com.clinic.schedule.entity.Appointment;
import com.clinic.schedule.service.ScheduleService;
import com.clinic.util.Constants;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ClinicFacade {

    private final PatientService patientService;
    private final ScheduleService scheduleService;
    private final ClinicalHistoryService clinicalHistoryService;
    private final PrescriptionService prescriptionService;
    private final LaboratoryService laboratoryService;

    public ClinicFacade(PatientService patientService,
                        ScheduleService scheduleService,
                        ClinicalHistoryService clinicalHistoryService,
                        PrescriptionService prescriptionService,
                        LaboratoryService laboratoryService) {
        this.patientService = patientService;
        this.scheduleService = scheduleService;
        this.clinicalHistoryService = clinicalHistoryService;
        this.prescriptionService = prescriptionService;
        this.laboratoryService = laboratoryService;
    }

    public ScheduleAppointmentResponse scheduleAppointment(String patientId, String specialty, LocalDateTime appointmentDate) {
        if (!patientService.existsById(patientId)) {
            throw new PatientNotFoundException(Constants.PATIENT_NOT_FOUND);
        }

        ScheduleAppointmentResponse response = scheduleService.scheduleAppointment(patientId, specialty, appointmentDate);

        clinicalHistoryService.registerConsultation(
                patientId,
                response.getDoctorName(),
                "Scheduled appointment - " + specialty,
                "Appointment scheduled for " + appointmentDate
        );

        return response;
    }

    public CompleteHistoryResponse getCompleteHistory(String patientId) {
        Patient patient = patientService.getPatientEntity(patientId);

        PatientResponse patientResponse = PatientResponse.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .documentType(patient.getDocumentType())
                .document(patient.getDocument())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .birthDate(patient.getBirthDate())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();

        List<Appointment> appointments = scheduleService.getAppointmentsByPatientId(patientId);
        List<CompleteHistoryResponse.AppointmentSummary> appointmentSummaries = appointments.stream()
                .map(a -> CompleteHistoryResponse.AppointmentSummary.builder()
                        .appointmentId(a.getId())
                        .doctorId(a.getDoctorId())
                        .appointmentDate(a.getAppointmentDate().toString())
                        .status(a.getStatus().name())
                        .build())
                .collect(Collectors.toList());

        ClinicalHistoryResponse history = clinicalHistoryService.getHistory(patientId);

        List<PrescriptionResponse> activePrescriptions = prescriptionService.getActivePrescriptions(patientId);

        List<LabResultResponse> labResults = laboratoryService.getResults(patientId);

        return CompleteHistoryResponse.builder()
                .patient(patientResponse)
                .appointments(appointmentSummaries)
                .consultations(history.getConsultations())
                .allergies(history.getAllergies())
                .activePrescriptions(activePrescriptions)
                .laboratoryResults(labResults)
                .build();
    }

    public PrescriptionResponse generatePrescription(String patientId, List<MedicationRequest> medications) {
        if (!patientService.existsById(patientId)) {
            throw new PatientNotFoundException(Constants.PATIENT_NOT_FOUND);
        }

        List<String> patientAllergies = clinicalHistoryService.getAllergyNames(patientId);
        List<String> allergyWarnings = new ArrayList<>();

        for (MedicationRequest medication : medications) {
            String medNameLower = medication.getName().toLowerCase();
            for (String allergy : patientAllergies) {
                if (medNameLower.contains(allergy) || allergy.contains(medNameLower)) {
                    allergyWarnings.add("Warning: " + medication.getName() + " may conflict with allergy: " + allergy);
                }
            }
        }

        CreatePrescriptionRequest request = new CreatePrescriptionRequest();
        request.setPatientId(patientId);
        request.setMedications(medications);

        return prescriptionService.createPrescription(request, allergyWarnings);
    }

    public RequestLabTestResponse requestLabTests(String patientId, List<String> testNames) {
        if (!patientService.existsById(patientId)) {
            throw new PatientNotFoundException(Constants.PATIENT_NOT_FOUND);
        }

        return laboratoryService.requestLabTests(patientId, testNames);
    }
}
