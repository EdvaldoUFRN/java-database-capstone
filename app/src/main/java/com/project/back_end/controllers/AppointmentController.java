package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final Service service;

    @Autowired
    public AppointmentController(AppointmentService appointmentService, Service service) {
        this.appointmentService = appointmentService;
        this.service = service;
    }

    // 3. Método getAppointments
    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<?> getAppointments(
            @PathVariable("date") String date,
            @PathVariable("patientName") String patientName,
            @PathVariable("token") String token) {

        // Valida o token para o papel "doctor"
        ResponseEntity<Map<String, String>> tokenResponse = service.validateToken(token, "doctor");
        if (tokenResponse != null) {
            return tokenResponse;
        }

        LocalDate appointmentDate = LocalDate.parse(date);
        // "null" literal vindo da URL é tratado como vazio
        String nameFilter = patientName.equals("null") ? "" : patientName;

        return ResponseEntity.ok(appointmentService.getAppointment(nameFilter, appointmentDate, token));
    }

    // 4. Método bookAppointment
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> bookAppointment(
            @PathVariable("token") String token,
            @RequestBody Appointment appointment) {

        Map<String, String> response = new HashMap<>();

        // Valida o token (Segurança)
        ResponseEntity<Map<String, String>> tokenResponse = service.validateToken(token, "patient");
        if (tokenResponse != null) return tokenResponse;

        // Chame diretamente o service de negócio
        int result = appointmentService.bookAppointment(appointment);

        if (result == 1) {
            response.put("message", "Compromisso agendado com sucesso.");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            // Se o result for 0, agora sabemos que veio da lógica interna do AppointmentService
            response.put("message", "Horário não disponível ou erro interno.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
    }

    // 5. Método updateAppointment
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(
            @PathVariable("token") String token,
            @RequestBody Appointment appointment) {

        ResponseEntity<Map<String, String>> tokenResponse = service.validateToken(token, "patient");
        if (tokenResponse != null) {
            return tokenResponse;
        }

        return appointmentService.updateAppointment(appointment);
    }

    // 6. Método cancelAppointment
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(
            @PathVariable("id") long id,
            @PathVariable("token") String token) {

        ResponseEntity<Map<String, String>> tokenResponse = service.validateToken(token, "patient");
        if (tokenResponse != null) {
            return tokenResponse;
        }

        return appointmentService.cancelAppointment(id, token);
    }
}