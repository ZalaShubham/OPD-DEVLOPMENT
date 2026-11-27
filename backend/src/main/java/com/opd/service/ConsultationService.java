package com.opd.service;

import com.opd.dto.ConsultationRequest;
import com.opd.dto.ConsultationResponse;
import com.opd.entity.Consultation;
import com.opd.entity.ConsultationStatus;
import com.opd.exception.ConflictException;
import com.opd.exception.ResourceNotFoundException;
import com.opd.repository.ConsultationRepository;
import com.opd.service.PatientService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final AppointmentService appointmentService;
    private final PatientService patientService;

    public ConsultationService(ConsultationRepository consultationRepository, AppointmentService appointmentService,
                               PatientService patientService) {
        this.consultationRepository = consultationRepository;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
    }

    public ConsultationResponse create(ConsultationRequest request) {
        var appointment = appointmentService.getAppointment(request.appointmentId());
        if (consultationRepository.existsByAppointmentId(appointment.getId())) {
            throw new ConflictException("This appointment already has a consultation summary.");
        }
        Consultation consultation = new Consultation(appointment, request.bloodPressure().trim(),
                request.temperature(), request.notes().trim());
        return ConsultationResponse.from(consultationRepository.save(consultation));
    }

    public ConsultationResponse complete(Long id) {
        Consultation consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation " + id + " was not found."));
        if (consultation.getStatus() == ConsultationStatus.COMPLETED) {
            throw new ConflictException("This consultation is already completed.");
        }
        consultation.markCompleted();
        consultation.getAppointment().markCompleted();
        return ConsultationResponse.from(consultation);
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> findByPatient(Long patientId) {
        patientService.getPatient(patientId);
        List<Consultation> consultations = consultationRepository
                .findByAppointmentPatientIdAndStatusOrderByAppointmentAppointmentDateDescAppointmentAppointmentTimeDesc(
                        patientId, ConsultationStatus.COMPLETED);
        return consultations.stream().map(ConsultationResponse::from).toList();
    }
}
