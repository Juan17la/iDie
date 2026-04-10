package com.clinic.clinicalhistory.service;

import com.clinic.clinicalhistory.dto.request.AllergyRequest;
import com.clinic.clinicalhistory.dto.request.ConsultationRequest;
import com.clinic.clinicalhistory.dto.response.AllergyResponse;
import com.clinic.clinicalhistory.dto.response.ClinicalHistoryResponse;
import com.clinic.clinicalhistory.dto.response.ConsultationResponse;
import com.clinic.clinicalhistory.entity.Allergy;
import com.clinic.clinicalhistory.entity.Consultation;
import com.clinic.clinicalhistory.entity.Severity;
import com.clinic.clinicalhistory.repository.AllergyRepository;
import com.clinic.clinicalhistory.repository.ConsultationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ClinicalHistoryService {

    private final ConsultationRepository consultationRepository;
    private final AllergyRepository allergyRepository;

    public ClinicalHistoryService(ConsultationRepository consultationRepository,
                                  AllergyRepository allergyRepository) {
        this.consultationRepository = consultationRepository;
        this.allergyRepository = allergyRepository;
    }

    public ConsultationResponse registerConsultation(ConsultationRequest request) {
        Consultation consultation = Consultation.builder()
                .id(UUID.randomUUID().toString())
                .patientId(request.getPatientId())
                .consultationDate(LocalDateTime.now())
                .doctorName(request.getDoctorName())
                .diagnosis(request.getDiagnosis())
                .notes(request.getNotes())
                .build();

        consultationRepository.save(consultation);

        return toConsultationResponse(consultation);
    }

    public ConsultationResponse registerConsultation(String patientId, String doctorName, String diagnosis, String notes) {
        Consultation consultation = Consultation.builder()
                .id(UUID.randomUUID().toString())
                .patientId(patientId)
                .consultationDate(LocalDateTime.now())
                .doctorName(doctorName)
                .diagnosis(diagnosis)
                .notes(notes)
                .build();

        consultationRepository.save(consultation);

        return toConsultationResponse(consultation);
    }

    public AllergyResponse registerAllergy(AllergyRequest request) {
        Allergy allergy = Allergy.builder()
                .id(UUID.randomUUID().toString())
                .patientId(request.getPatientId())
                .allergyName(request.getAllergyName())
                .severity(Severity.valueOf(request.getSeverity().toUpperCase()))
                .build();

        allergyRepository.save(allergy);

        return toAllergyResponse(allergy);
    }

    public ClinicalHistoryResponse getHistory(String patientId) {
        List<ConsultationResponse> consultations = consultationRepository.findByPatientId(patientId)
                .stream()
                .map(this::toConsultationResponse)
                .collect(Collectors.toList());

        List<AllergyResponse> allergies = allergyRepository.findByPatientId(patientId)
                .stream()
                .map(this::toAllergyResponse)
                .collect(Collectors.toList());

        return ClinicalHistoryResponse.builder()
                .patientId(patientId)
                .consultations(consultations)
                .allergies(allergies)
                .build();
    }

    public List<AllergyResponse> getAllergies(String patientId) {
        return allergyRepository.findByPatientId(patientId)
                .stream()
                .map(this::toAllergyResponse)
                .collect(Collectors.toList());
    }

    public List<String> getAllergyNames(String patientId) {
        return allergyRepository.findByPatientId(patientId)
                .stream()
                .map(Allergy::getAllergyName)
                .map(String::toLowerCase)
                .collect(Collectors.toList());
    }

    private ConsultationResponse toConsultationResponse(Consultation consultation) {
        return ConsultationResponse.builder()
                .id(consultation.getId())
                .patientId(consultation.getPatientId())
                .consultationDate(consultation.getConsultationDate())
                .doctorName(consultation.getDoctorName())
                .diagnosis(consultation.getDiagnosis())
                .notes(consultation.getNotes())
                .build();
    }

    private AllergyResponse toAllergyResponse(Allergy allergy) {
        return AllergyResponse.builder()
                .id(allergy.getId())
                .patientId(allergy.getPatientId())
                .allergyName(allergy.getAllergyName())
                .severity(allergy.getSeverity().name())
                .build();
    }
}
