package com.clinic.prescription.entity;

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
public class Prescription {

    private String id;
    private String patientId;
    private List<Medication> medications;
    private LocalDateTime prescriptionDate;
    private String duration;
    private PrescriptionStatus status;
}
