package com.clinic.clinicalhistory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationResponse {

    private String id;
    private String patientId;
    private LocalDateTime consultationDate;
    private String doctorName;
    private String diagnosis;
    private String notes;
}
