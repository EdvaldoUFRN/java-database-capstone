package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Doctor;
import com.project.back_end.services.DoctorService;
import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gerenciar operações relacionadas a médicos.
 * Expõe endpoints para CRUD, disponibilidade, login e filtragem.
 */
@RestController
@RequestMapping("${api.path}" + "doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final Service service;

    @Autowired
    public DoctorController(DoctorService doctorService, Service service) {
        this.doctorService = doctorService;
        this.service = service;
    }

    // 1. Obter Disponibilidade do Médico
    @GetMapping("/availability/{user}/{doctorId}/{date}/{token}")
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(
            @PathVariable("user") String user,
            @PathVariable("doctorId") Long doctorId,
            @PathVariable("date") String date,
            @PathVariable("token") String token) {

        // Valida o token para o tipo de usuário fornecido
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, user);
        if (tokenValidation != null) {
            Map<String, Object> errorResponse = new HashMap<>(tokenValidation.getBody());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        Map<String, Object> response = new HashMap<>();
        List<String> availability = doctorService.getDoctorAvailability(doctorId, LocalDate.parse(date));
        response.put("availability", availability);
        return ResponseEntity.ok(response);
    }

    // 2. Obter Lista de Médicos
    @GetMapping
    public ResponseEntity<Map<String, Object>> getDoctor() {
        Map<String, Object> response = new HashMap<>();
        response.put("doctors", doctorService.getDoctors());
        return ResponseEntity.ok(response);
    }

    // 3. Adicionar Novo Médico
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> saveDoctor(
            @RequestBody Doctor doctor,
            @PathVariable("token") String token) {

        Map<String, String> response = new HashMap<>();
        // Apenas Admin pode adicionar médicos
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "admin");
        if (tokenValidation != null) return tokenValidation;

        int result = doctorService.saveDoctor(doctor);
        return switch (result) {
            case 1 -> {
                response.put("message", "Médico adicionado ao db");
                yield ResponseEntity.status(HttpStatus.CREATED).body(response);
            }
            case -1 -> {
                response.put("message", "Médico já existe");
                yield ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            default -> {
                response.put("message", "Ocorreu algum erro interno");
                yield ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        };
    }

    // 4. Login do Médico
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> doctorLogin(@RequestBody Login login) {
        return doctorService.validateDoctor(login);
    }

    // 5. Atualizar Detalhes do Médico
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateDoctor(
            @RequestBody Doctor doctor,
            @PathVariable("token") String token) {

        Map<String, String> response = new HashMap<>();
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "admin");
        if (tokenValidation != null) return tokenValidation;

        int result = doctorService.updateDoctor(doctor);
        return switch (result) {
            case 1 -> {
                response.put("message", "Médico atualizado");
                yield ResponseEntity.ok(response);
            }
            case -1 -> {
                response.put("message", "Médico não encontrado");
                yield ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            default -> {
                response.put("message", "Ocorreu algum erro interno");
                yield ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        };
    }

    // 6. Excluir Médico
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> deleteDoctor(
            @PathVariable("id") long id,
            @PathVariable("token") String token) {

        Map<String, String> response = new HashMap<>();
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "admin");
        if (tokenValidation != null) return tokenValidation;

        int result = doctorService.deleteDoctor(id);
        return switch (result) {
            case 1 -> {
                response.put("message", "Médico excluído com sucesso");
                yield ResponseEntity.ok(response);
            }
            case -1 -> {
                response.put("message", "Médico não encontrado com id");
                yield ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            default -> {
                response.put("message", "Ocorreu algum erro interno");
                yield ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        };
    }

    // 7. Filtrar Médicos
    @GetMapping("/filter/{name}/{time}/{speciality}")
    public ResponseEntity<Map<String, Object>> filter(
            @PathVariable("name") String name,
            @PathVariable("time") String time,
            @PathVariable("speciality") String speciality) {

        // Trata strings "null" vindas da URL como valores nulos reais
        String nameParam = name.equals("null") ? null : name;
        String timeParam = time.equals("null") ? null : time;
        String specParam = speciality.equals("null") ? null : speciality;

        return ResponseEntity.ok(service.filterDoctor(nameParam, specParam, timeParam));
    }
}