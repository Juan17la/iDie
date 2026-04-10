package com.clinic.prescription.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponse {

    private String id;
    private String patientId;
    private List<MedicationResponse> medications;
    private LocalDateTime prescriptionDate;
    private String duration;
    private String status;
    private List<String> allergyWarnings;
}
