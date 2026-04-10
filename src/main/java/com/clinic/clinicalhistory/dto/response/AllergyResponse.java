package com.clinic.clinicalhistory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllergyResponse {

    private String id;
    private String patientId;
    private String allergyName;
    private String severity;
}
