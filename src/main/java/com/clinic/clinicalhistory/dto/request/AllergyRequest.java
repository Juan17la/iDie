package com.clinic.clinicalhistory.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllergyRequest {

    @NotBlank
    private String patientId;

    @NotBlank
    private String allergyName;

    @NotNull
    private String severity;
}
