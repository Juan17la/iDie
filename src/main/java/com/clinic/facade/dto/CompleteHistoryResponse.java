package com.clinic.facade.dto;

import com.clinic.clinicalhistory.dto.response.AllergyResponse;
import com.clinic.clinicalhistory.dto.response.ConsultationResponse;
import com.clinic.laboratory.dto.response.LabResultResponse;
import com.clinic.patient.dto.response.PatientResponse;
import com.clinic.prescription.dto.response.PrescriptionResponse;
import com.clinic.schedule.entity.Appointment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteHistoryResponse {

    private PatientResponse patient;
    private List<AppointmentSummary> appointments;
    private List<ConsultationResponse> consultations;
    private List<AllergyResponse> allergies;
    private List<PrescriptionResponse> activePrescriptions;
    private List<LabResultResponse> laboratoryResults;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppointmentSummary {
        private String appointmentId;
        private String doctorId;
        private String appointmentDate;
        private String status;
    }
}
