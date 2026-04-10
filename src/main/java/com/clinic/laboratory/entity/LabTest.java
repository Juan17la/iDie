package com.clinic.laboratory.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabTest {

    private String id;
    private String name;
    private double referenceMinValue;
    private double referenceMaxValue;
}
