package com.clinic.clinicalhistory.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Allergy {

    private String id;
    private String patientId;
    private String allergyName;
    private Severity severity;
}
