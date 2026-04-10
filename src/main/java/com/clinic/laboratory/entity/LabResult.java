package com.clinic.laboratory.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabResult {

    private String id;
    private String patientId;
    private String testName;
    private Double resultValue;
    private double referenceMin;
    private double referenceMax;
    private LocalDateTime testDate;
    private LabResultStatus status;
}
