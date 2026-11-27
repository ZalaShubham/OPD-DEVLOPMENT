package com.opd.dto;

import com.opd.entity.Consultation;
import com.opd.entity.ConsultationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record ConsultationResponse(
        Long id, Long appointmentId, Long patientId, String patientName, String doctorName,
        LocalDate appointmentDate, LocalTime appointmentTime, String bloodPressure,
        BigDecimal temperature, String notes, ConsultationStatus status
) {
    public static ConsultationResponse from(Consultation consultation) {
        var appointment = consultation.getAppointment();
        return new ConsultationResponse(consultation.getId(), appointment.getId(),
                appointment.getPatient().getId(), appointment.getPatient().getName(),
                appointment.getDoctorName(), appointment.getAppointmentDate(), appointment.getAppointmentTime(),
                consultation.getBloodPressure(), consultation.getTemperature(), consultation.getNotes(),
                consultation.getStatus());
    }
}
