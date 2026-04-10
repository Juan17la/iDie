package com.clinic.clinicalhistory.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationRequest {

    @NotBlank
    private String patientId;

    @NotBlank
    private String doctorName;

    @NotBlank
    private String diagnosis;

    private String notes;
}
