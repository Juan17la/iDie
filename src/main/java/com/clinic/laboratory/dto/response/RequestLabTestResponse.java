package com.clinic.laboratory.dto.response;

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
public class RequestLabTestResponse {

    private String patientId;
    private List<String> requestedTests;
    private LocalDateTime requestDate;
    private LocalDateTime estimatedCompletionDate;
    private String status;
}
