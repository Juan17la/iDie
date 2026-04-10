package com.clinic.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleAppointmentResponse {

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private String doctorName;
    private String specialty;
    private LocalDateTime appointmentDate;
    private String status;
    private String reminder;
}
