package com.project.back_end.controllers;

import com.project.back_end.models.Prescription;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.PrescriptionService;
import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("${api.path}" + "prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final Service service;
    private final AppointmentService appointmentService;

    @Autowired
    public PrescriptionController(PrescriptionService prescriptionService,
                                  Service service,
                                  AppointmentService appointmentService) {
        this.prescriptionService = prescriptionService;
        this.service = service;
        this.appointmentService = appointmentService;
    }

    // 3. Salvar Prescrição
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> savePrescription(
            @PathVariable("token") String token,
            @RequestBody Prescription prescription) {

        // Valida se o usuário é um médico
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "doctor");
        if (tokenValidation != null) return tokenValidation;

        // Salva a prescrição no MongoDB via PrescriptionService
        ResponseEntity<Map<String, String>> response = prescriptionService.savePrescription(prescription);

        // Se a prescrição foi salva com sucesso, atualizamos o status da consulta para "concluída" (ex: status 1)
        if (response.getStatusCode() == HttpStatus.CREATED) {
            appointmentService.changeStatus(1, prescription.getAppointmentId());
        }

        return response;
    }

    // 4. Obter Prescrição por ID da Consulta
    @GetMapping("/{appointmentId}/{token}")
    public ResponseEntity<Map<String, Object>> getPrescription(
            @PathVariable("appointmentId") Long appointmentId,
            @PathVariable("token") String token) {

        // Valida o token para garantir acesso apenas a médicos
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "doctor");
        if (tokenValidation != null) {
            Map<String, Object> errorResponse = new HashMap<>(tokenValidation.getBody());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        return prescriptionService.getPrescription(appointmentId);
    }
}