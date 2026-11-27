package com.opd.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "consultations")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @Column(name = "blood_pressure", nullable = false, length = 20)
    private String bloodPressure;

    @Column(nullable = false, precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column(nullable = false, length = 2000)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConsultationStatus status = ConsultationStatus.IN_PROGRESS;

    protected Consultation() {
    }

    public Consultation(Appointment appointment, String bloodPressure, BigDecimal temperature, String notes) {
        this.appointment = appointment;
        this.bloodPressure = bloodPressure;
        this.temperature = temperature;
        this.notes = notes;
        this.status = ConsultationStatus.IN_PROGRESS;
    }

    public Long getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public String getBloodPressure() { return bloodPressure; }
    public BigDecimal getTemperature() { return temperature; }
    public String getNotes() { return notes; }
    public ConsultationStatus getStatus() { return status; }
    public void markCompleted() { this.status = ConsultationStatus.COMPLETED; }
}
