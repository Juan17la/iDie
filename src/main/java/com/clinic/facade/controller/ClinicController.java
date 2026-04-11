package com.clinic.facade.controller;

import com.clinic.clinicalhistory.dto.request.AllergyAuthenticatedRequest;
import com.clinic.clinicalhistory.dto.request.AllergyRequest;
import com.clinic.clinicalhistory.dto.request.ConsultationAuthenticatedRequest;
import com.clinic.clinicalhistory.dto.request.ConsultationRequest;
import com.clinic.clinicalhistory.dto.response.AllergyResponse;
import com.clinic.clinicalhistory.dto.response.ConsultationResponse;
import com.clinic.clinicalhistory.service.ClinicalHistoryService;
import com.clinic.facade.ClinicFacade;
import com.clinic.facade.dto.CompleteHistoryResponse;
import com.clinic.laboratory.dto.request.RequestLabTestAuthenticatedRequest;
import com.clinic.laboratory.dto.request.RequestLabTestRequest;
import com.clinic.laboratory.dto.response.LabResultResponse;
import com.clinic.laboratory.dto.response.RequestLabTestResponse;
import com.clinic.patient.dto.request.PatientRegisterRequest;
import com.clinic.patient.dto.response.PatientProfileResponse;
import com.clinic.patient.dto.response.PatientResponse;
import com.clinic.patient.service.PatientService;
import com.clinic.prescription.dto.request.CreatePrescriptionAuthenticatedRequest;
import com.clinic.prescription.dto.request.CreatePrescriptionRequest;
import com.clinic.prescription.dto.response.PrescriptionResponse;
import com.clinic.schedule.dto.request.ScheduleAppointmentAuthenticatedRequest;
import com.clinic.schedule.dto.request.ScheduleAppointmentRequest;
import com.clinic.schedule.dto.response.CancelAppointmentResponse;
import com.clinic.schedule.dto.response.DoctorResponse;
import com.clinic.schedule.dto.response.ScheduleAppointmentResponse;
import com.clinic.schedule.service.ScheduleService;
import com.clinic.auth.service.JwtService;
import com.clinic.util.ApiResponse;
import com.clinic.util.AuthenticationUtil;
import com.clinic.util.Constants;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clinic")
public class ClinicController {

    private final ClinicFacade clinicFacade;
    private final PatientService patientService;
    private final ScheduleService scheduleService;
    private final ClinicalHistoryService clinicalHistoryService;
    private final JwtService jwtService;

    public ClinicController(ClinicFacade clinicFacade,
                            PatientService patientService,
                            ScheduleService scheduleService,
                            ClinicalHistoryService clinicalHistoryService,
                            JwtService jwtService) {
        this.clinicFacade = clinicFacade;
        this.patientService = patientService;
        this.scheduleService = scheduleService;
        this.clinicalHistoryService = clinicalHistoryService;
        this.jwtService = jwtService;
    }

    private String extractEmailFromAuthHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid authorization header");
        }
        String token = authHeader.substring(7);
        Claims claims = jwtService.validateToken(token);
        if (claims == null) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        return AuthenticationUtil.extractEmailFromClaims(claims);
    }

    @PostMapping("/patient")
    public ResponseEntity<ApiResponse<PatientResponse>> registerPatient(
            @Valid @RequestBody PatientRegisterRequest request) {
        PatientResponse response = patientService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.PATIENT_REGISTERED, response));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatient(@PathVariable String patientId) {
        PatientProfileResponse response = patientService.getProfile(patientId);
        return ResponseEntity.ok(ApiResponse.ok(Constants.PATIENT_FOUND, response));
    }

    @PostMapping("/appointment")
    public ResponseEntity<ApiResponse<ScheduleAppointmentResponse>> scheduleAppointment(
            @Valid @RequestBody ScheduleAppointmentRequest request) {
        ScheduleAppointmentResponse response = clinicFacade.scheduleAppointment(
                request.getPatientId(), request.getSpecialty(), request.getDate());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.APPOINTMENT_SCHEDULED, response));
    }

    @DeleteMapping("/appointment/{appointmentId}")
    public ResponseEntity<ApiResponse<CancelAppointmentResponse>> cancelAppointment(
            @PathVariable String appointmentId) {
        CancelAppointmentResponse response = scheduleService.cancelAppointment(appointmentId);
        return ResponseEntity.ok(ApiResponse.ok(Constants.APPOINTMENT_CANCELLED, response));
    }

    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse<List<DoctorResponse>>> getDoctors(
            @RequestParam String specialty) {
        List<DoctorResponse> response = scheduleService.getDoctorsBySpecialty(specialty);
        return ResponseEntity.ok(ApiResponse.ok(Constants.DOCTORS_FOUND, response));
    }

    @GetMapping("/history/{patientId}")
    public ResponseEntity<ApiResponse<CompleteHistoryResponse>> getCompleteHistory(
            @PathVariable String patientId) {
        CompleteHistoryResponse response = clinicFacade.getCompleteHistory(patientId);
        return ResponseEntity.ok(ApiResponse.ok(Constants.HISTORY_FOUND, response));
    }

    @PostMapping("/consultation")
    public ResponseEntity<ApiResponse<ConsultationResponse>> registerConsultation(
            @Valid @RequestBody ConsultationRequest request) {
        ConsultationResponse response = clinicalHistoryService.registerConsultation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.CONSULTATION_REGISTERED, response));
    }

    @PostMapping("/allergy")
    public ResponseEntity<ApiResponse<AllergyResponse>> registerAllergy(
            @Valid @RequestBody AllergyRequest request) {
        AllergyResponse response = clinicalHistoryService.registerAllergy(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.ALLERGY_REGISTERED, response));
    }

    @PostMapping("/prescription")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(
            @Valid @RequestBody CreatePrescriptionRequest request) {
        PrescriptionResponse response = clinicFacade.generatePrescription(
                request.getPatientId(), request.getMedications());
        String message = response.getAllergyWarnings().isEmpty()
                ? Constants.PRESCRIPTION_CREATED
                : Constants.PRESCRIPTION_ALLERGY_WARNING;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(message, response));
    }

    @PostMapping("/laboratory")
    public ResponseEntity<ApiResponse<RequestLabTestResponse>> requestLabTests(
            @Valid @RequestBody RequestLabTestRequest request) {
        RequestLabTestResponse response = clinicFacade.requestLabTests(
                request.getPatientId(), request.getTestNames());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.LAB_TEST_REQUESTED, response));
    }

    @GetMapping("/laboratory/{patientId}")
    public ResponseEntity<ApiResponse<List<LabResultResponse>>> getLabResults(
            @PathVariable String patientId) {
        List<LabResultResponse> response = clinicFacade.getCompleteHistory(patientId).getLaboratoryResults();
        return ResponseEntity.ok(ApiResponse.ok(Constants.LAB_RESULTS_FOUND, response));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getAuthenticatedPatientProfile(
            @RequestHeader("Authorization") String authHeader) {
        String email = extractEmailFromAuthHeader(authHeader);
        PatientProfileResponse response = patientService.getProfileByEmail(email);
        return ResponseEntity.ok(ApiResponse.ok(Constants.PATIENT_FOUND, response));
    }

    @PostMapping("/appointment-authenticated")
    public ResponseEntity<ApiResponse<ScheduleAppointmentResponse>> scheduleAppointmentAuthenticated(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ScheduleAppointmentAuthenticatedRequest request) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        ScheduleAppointmentResponse response = clinicFacade.scheduleAppointment(
                patientId, request.getSpecialty(), request.getDate());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.APPOINTMENT_SCHEDULED, response));
    }

    @GetMapping("/history-authenticated")
    public ResponseEntity<ApiResponse<CompleteHistoryResponse>> getAuthenticatedPatientHistory(
            @RequestHeader("Authorization") String authHeader) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        CompleteHistoryResponse response = clinicFacade.getCompleteHistory(patientId);
        return ResponseEntity.ok(ApiResponse.ok(Constants.HISTORY_FOUND, response));
    }

    @PostMapping("/prescription-authenticated")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescriptionAuthenticated(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreatePrescriptionAuthenticatedRequest request) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        PrescriptionResponse response = clinicFacade.generatePrescription(patientId, request.getMedications());
        String message = response.getAllergyWarnings().isEmpty()
                ? Constants.PRESCRIPTION_CREATED
                : Constants.PRESCRIPTION_ALLERGY_WARNING;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(message, response));
    }

    @PostMapping("/laboratory-authenticated")
    public ResponseEntity<ApiResponse<RequestLabTestResponse>> requestLabTestsAuthenticated(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody RequestLabTestAuthenticatedRequest request) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        RequestLabTestResponse response = clinicFacade.requestLabTests(patientId, request.getTestNames());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.LAB_TEST_REQUESTED, response));
    }

    @GetMapping("/laboratory-authenticated")
    public ResponseEntity<ApiResponse<List<LabResultResponse>>> getAuthenticatedLabResults(
            @RequestHeader("Authorization") String authHeader) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        List<LabResultResponse> response = clinicFacade.getCompleteHistory(patientId).getLaboratoryResults();
        return ResponseEntity.ok(ApiResponse.ok(Constants.LAB_RESULTS_FOUND, response));
    }

    @PostMapping("/consultation-authenticated")
    public ResponseEntity<ApiResponse<ConsultationResponse>> registerConsultationAuthenticated(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ConsultationAuthenticatedRequest request) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        ConsultationRequest consultationRequest = new ConsultationRequest();
        consultationRequest.setPatientId(patientId);
        consultationRequest.setDoctorName(request.getDoctorName());
        consultationRequest.setDiagnosis(request.getDiagnosis());
        consultationRequest.setNotes(request.getNotes());
        ConsultationResponse response = clinicalHistoryService.registerConsultation(consultationRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.CONSULTATION_REGISTERED, response));
    }

    @PostMapping("/allergy-authenticated")
    public ResponseEntity<ApiResponse<AllergyResponse>> registerAllergyAuthenticated(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody AllergyAuthenticatedRequest request) {
        String email = extractEmailFromAuthHeader(authHeader);
        String patientId = patientService.getPatientByEmail(email).getId();
        AllergyRequest allergyRequest = new AllergyRequest();
        allergyRequest.setPatientId(patientId);
        allergyRequest.setAllergyName(request.getAllergyName());
        allergyRequest.setSeverity(request.getSeverity());
        AllergyResponse response = clinicalHistoryService.registerAllergy(allergyRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Constants.ALLERGY_REGISTERED, response));
    }
}
