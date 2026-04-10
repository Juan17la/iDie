package com.clinic.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleAppointmentRequest {

    @NotBlank
    private String patientId;

    @NotBlank
    private String specialty;

    @NotNull
    private LocalDateTime date;
}
