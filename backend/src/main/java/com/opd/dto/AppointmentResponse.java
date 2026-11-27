package com.opd.dto;

import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import com.opd.entity.Gender;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
        Long id, Long patientId, String patientName, Gender patientGender, Integer patientAge, String patientPhone,
        String doctorName,
        LocalDate appointmentDate, LocalTime appointmentTime, AppointmentStatus status
) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(appointment.getId(), appointment.getPatient().getId(),
                appointment.getPatient().getName(), appointment.getPatient().getGender(),
                appointment.getPatient().getAge(), appointment.getPatient().getPhone(), appointment.getDoctorName(),
                appointment.getAppointmentDate(), appointment.getAppointmentTime(), appointment.getStatus());
    }
}
