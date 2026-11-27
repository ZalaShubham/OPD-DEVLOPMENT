package com.opd;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:opdtest;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
        })
class OpdWorkflowIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void completesPatientAppointmentAndConsultationWorkflow() {
        Map<String, Object> patientRequest = Map.of(
                "name", "Demo Patient",
                "gender", "FEMALE",
                "age", 34,
                "phone", "9876543210");
        ResponseEntity<Map> patientResponse = rest.postForEntity("/api/patients", patientRequest, Map.class);
        assertThat(patientResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long patientId = ((Number) patientResponse.getBody().get("id")).longValue();
        assertThat(rest.getForEntity("/api/patients", List.class).getBody()).hasSize(1);
        assertThat(rest.getForEntity("/api/patients/search?keyword=Demo", List.class).getBody()).hasSize(1);
        assertThat(rest.getForEntity("/api/patients/search?keyword=987654", List.class).getBody()).hasSize(1);

        ResponseEntity<Map> invalidPatient = rest.postForEntity("/api/appointments",
                Map.of("patientId", 999999, "doctorName", "Dr. Test",
                        "appointmentDate", LocalDate.now().toString(), "appointmentTime", "10:30:00"),
                Map.class);
        assertThat(invalidPatient.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<Map> appointmentResponse = rest.postForEntity("/api/appointments",
                Map.of("patientId", patientId, "doctorName", "Dr. Test",
                        "appointmentDate", LocalDate.now().toString(),
                        "appointmentTime", LocalTime.of(10, 30).toString()),
                Map.class);
        assertThat(appointmentResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long appointmentId = ((Number) appointmentResponse.getBody().get("id")).longValue();
        assertThat(rest.getForEntity("/api/appointments/today", List.class).getBody()).hasSize(1);
        assertThat(appointmentResponse.getBody().get("patientName")).isEqualTo("Demo Patient");

        Map<String, Object> consultationRequest = Map.of(
                "appointmentId", appointmentId,
                "bloodPressure", "120/80",
                "temperature", 36.8,
                "notes", "Patient stable. Follow-up in one week.");
        ResponseEntity<Map> consultationResponse =
                rest.postForEntity("/api/consultations", consultationRequest, Map.class);
        assertThat(consultationResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long consultationId = ((Number) consultationResponse.getBody().get("id")).longValue();

        ResponseEntity<Map> duplicate = rest.postForEntity("/api/consultations", consultationRequest, Map.class);
        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(rest.getForEntity("/api/consultations/patient/" + patientId, List.class).getBody()).isEmpty();

        rest.put("/api/consultations/" + consultationId + "/complete", null);
        ResponseEntity<Map> completedAppointment =
                rest.getForEntity("/api/appointments/" + appointmentId, Map.class);
        assertThat(completedAppointment.getBody().get("status")).isEqualTo("COMPLETED");
        assertThat(rest.getForEntity("/api/consultations/patient/" + patientId, List.class).getBody()).hasSize(1);

        ResponseEntity<Map> completedAgain =
                rest.exchange("/api/consultations/" + consultationId + "/complete",
                        org.springframework.http.HttpMethod.PUT, null, Map.class);
        assertThat(completedAgain.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map> invalidPatientRequest = rest.postForEntity("/api/patients",
                Map.of("name", "", "gender", "OTHER", "age", 15, "phone", "1234567890"), Map.class);
        assertThat(invalidPatientRequest.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
