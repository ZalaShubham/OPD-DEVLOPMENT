package com.opd.repository;

import com.opd.entity.Consultation;
import com.opd.entity.ConsultationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    boolean existsByAppointmentId(Long appointmentId);
    List<Consultation> findByAppointmentPatientIdAndStatusOrderByAppointmentAppointmentDateDescAppointmentAppointmentTimeDesc(
            Long patientId, ConsultationStatus status);
}
