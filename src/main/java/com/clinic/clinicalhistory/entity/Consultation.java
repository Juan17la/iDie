package com.clinic.clinicalhistory.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Consultation {

    private String id;
    private String patientId;
    private LocalDateTime consultationDate;
    private String doctorName;
    private String diagnosis;
    private String notes;
}
