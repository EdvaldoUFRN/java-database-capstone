package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador REST para gerenciar operações relacionadas a pacientes.
 * Lida com registro, login, detalhes de perfil e histórico de consultas.
 */
@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final Service service;

    @Autowired
    public PatientController(PatientService patientService, Service service) {
        this.patientService = patientService;
        this.service = service;
    }

    // 1. Obter Detalhes do Paciente
    @GetMapping("/{token}")
    public ResponseEntity<Map<String, Object>> getPatient(@PathVariable("token") String token) {
        // Valida o token para o papel de "patient"
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");
        if (tokenValidation != null) {
            Map<String, Object> errorResponse = new HashMap<>(tokenValidation.getBody());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        // Se o token for válido, busca os detalhes
        return patientService.getPatientDetails(token);
    }

    // 2. Criar um Novo Paciente (Registro)
    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(@RequestBody Patient patient) {
        Map<String, String> response = new HashMap<>();

        // Valida se o paciente já existe por e-mail ou telefone
        if (!service.validatePatient(patient)) {
            response.put("message", "Paciente com e-mail ou número de telefone já existe");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // Tenta criar o registro
        int result = patientService.createPatient(patient);
        if (result == 1) {
            response.put("message", "Cadastro bem-sucedido");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            response.put("message", "Erro interno do servidor");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 3. Login do Paciente
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Login login) {
        // Delega a validação de login para o serviço comum
        return service.validatePatientLogin(login);
    }

    // 4. Obter Consultas do Paciente
    @GetMapping("/{id}/{token}")
    public ResponseEntity<Map<String, Object>> getPatientAppointment(
            @PathVariable("id") Long id,
            @PathVariable("token") String token) {

        // Valida o token antes de permitir acesso às consultas
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");
        if (tokenValidation != null) {
            Map<String, Object> errorResponse = new HashMap<>(tokenValidation.getBody());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        return patientService.getPatientAppointment(id, token);
    }

    // 5. Filtrar Consultas do Paciente
    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<Map<String, Object>> filterPatientAppointment(
            @PathVariable("condition") String condition,
            @PathVariable("name") String name,
            @PathVariable("token") String token) {

        // Valida o token para garantir autorização
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");
        if (tokenValidation != null) {
            Map<String, Object> errorResponse = new HashMap<>(tokenValidation.getBody());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        // Trata valores nulos enviados pela URL
        String conditionParam = condition.equals("null") ? null : condition;
        String nameParam = name.equals("null") ? null : name;

        // Delega a filtragem complexa para o serviço
        return service.filterPatient(conditionParam, nameParam, token);
    }
}