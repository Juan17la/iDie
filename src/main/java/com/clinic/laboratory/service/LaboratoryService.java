package com.clinic.laboratory.service;

import com.clinic.laboratory.dto.response.LabResultResponse;
import com.clinic.laboratory.dto.response.RequestLabTestResponse;
import com.clinic.laboratory.entity.LabResult;
import com.clinic.laboratory.entity.LabResultStatus;
import com.clinic.laboratory.entity.LabTest;
import com.clinic.laboratory.repository.LabResultRepository;
import com.clinic.laboratory.repository.LabTestRepository;
import com.clinic.util.Constants;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LaboratoryService {

    private final LabTestRepository labTestRepository;
    private final LabResultRepository labResultRepository;
    private final Random random = new Random();

    public LaboratoryService(LabTestRepository labTestRepository, LabResultRepository labResultRepository) {
        this.labTestRepository = labTestRepository;
        this.labResultRepository = labResultRepository;
    }

    public RequestLabTestResponse requestLabTests(String patientId, List<String> testNames) {
        List<String> validTests = new ArrayList<>();

        for (String testName : testNames) {
            LabTest labTest = labTestRepository.findByName(testName).orElse(null);
            if (labTest != null) {
                double simulatedValue = labTest.getReferenceMinValue()
                        + (random.nextDouble() * (labTest.getReferenceMaxValue() - labTest.getReferenceMinValue()) * 1.3);
                simulatedValue = Math.round(simulatedValue * 100.0) / 100.0;

                LabResult result = LabResult.builder()
                        .id(UUID.randomUUID().toString())
                        .patientId(patientId)
                        .testName(testName)
                        .resultValue(simulatedValue)
                        .referenceMin(labTest.getReferenceMinValue())
                        .referenceMax(labTest.getReferenceMaxValue())
                        .testDate(LocalDateTime.now())
                        .status(LabResultStatus.PENDING)
                        .build();

                labResultRepository.save(result);
                validTests.add(testName);
            }
        }

        return RequestLabTestResponse.builder()
                .patientId(patientId)
                .requestedTests(validTests)
                .requestDate(LocalDateTime.now())
                .estimatedCompletionDate(LocalDateTime.now().plusDays(Constants.LAB_RESULT_DAYS))
                .status(LabResultStatus.PENDING.name())
                .build();
    }

    public List<LabResultResponse> getResults(String patientId) {
        return labResultRepository.findByPatientId(patientId).stream()
                .map(this::toLabResultResponse)
                .collect(Collectors.toList());
    }

    private LabResultResponse toLabResultResponse(LabResult result) {
        return LabResultResponse.builder()
                .id(result.getId())
                .patientId(result.getPatientId())
                .testName(result.getTestName())
                .resultValue(result.getResultValue())
                .referenceMin(result.getReferenceMin())
                .referenceMax(result.getReferenceMax())
                .testDate(result.getTestDate())
                .status(result.getStatus().name())
                .build();
    }
}
