package com.clinic.laboratory.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestLabTestAuthenticatedRequest {

    @NotEmpty
    private List<String> testNames;
}
