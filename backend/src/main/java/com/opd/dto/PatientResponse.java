package com.opd.dto;

import com.opd.entity.Gender;
import com.opd.entity.Patient;

public record PatientResponse(Long id, String name, Gender gender, Integer age, String phone) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(patient.getId(), patient.getName(), patient.getGender(),
                patient.getAge(), patient.getPhone());
    }
}
