package com.clinic.clinicalhistory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClinicalHistoryResponse {

    private String patientId;
    private List<ConsultationResponse> consultations;
    private List<AllergyResponse> allergies;
}
