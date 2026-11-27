package com.opd.controller;

import com.opd.dto.ConsultationRequest;
import com.opd.dto.ConsultationResponse;
import com.opd.service.ConsultationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultationResponse create(@Valid @RequestBody ConsultationRequest request) {
        return consultationService.create(request);
    }

    @PutMapping("/{id}/complete")
    public ConsultationResponse complete(@PathVariable Long id) {
        return consultationService.complete(id);
    }

    @GetMapping("/patient/{patientId}")
    public List<ConsultationResponse> findByPatient(@PathVariable Long patientId) {
        return consultationService.findByPatient(patientId);
    }
}
