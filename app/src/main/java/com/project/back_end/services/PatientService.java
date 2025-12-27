package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    @Autowired
    public PatientService(PatientRepository patientRepository,
                          AppointmentRepository appointmentRepository,
                          TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // 1. Criar novo paciente
    @Transactional
    public int createPatient(Patient patient) {

            patientRepository.save(patient);
            return 1;

    }

    // 2. Recuperar consultas do paciente com validação de Token
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long id, String token) {
        Map<String, Object> response = new HashMap<>();
        String emailFromToken = tokenService.extractEmail(token);
        Patient patient = patientRepository.findByEmail(emailFromToken);

        if (patient == null || !patient.getId().equals(id)) {
            response.put("message", "Acesso não autorizado.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<Appointment> appointments = appointmentRepository.findByPatientId(id);
        response.put("appointments", convertToDTOList(appointments));
        return ResponseEntity.ok(response);
    }

    // 3. Filtrar por condição (past/future)
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByCondition(String condition, Long id) {
        int status = condition.equalsIgnoreCase("past") ? 1 : 0;
        List<Appointment> appointments = appointmentRepository.findByPatient_IdAndStatusOrderByAppointmentTimeAsc(id, status);

        Map<String, Object> response = new HashMap<>();
        response.put("appointments", convertToDTOList(appointments));
        return ResponseEntity.ok(response);
    }

    // 4. Filtrar por nome do médico
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctor(String name, Long patientId) {
        List<Appointment> appointments = appointmentRepository.filterByDoctorNameAndPatientId(name, patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("appointments", convertToDTOList(appointments));
        return ResponseEntity.ok(response);
    }

    // 5. Filtrar por médico e condição (past/future)
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctorAndCondition(String condition, String name, long patientId) {
        int status = condition.equalsIgnoreCase("past") ? 1 : 0;
        List<Appointment> appointments = appointmentRepository.filterByDoctorNameAndPatientIdAndStatus(name, patientId, status);

        Map<String, Object> response = new HashMap<>();
        response.put("appointments", convertToDTOList(appointments));
        return ResponseEntity.ok(response);
    }

    // 6. Buscar detalhes do paciente pelo Token
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientDetails(String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            String email = tokenService.extractEmail(token);
            Patient patient = patientRepository.findByEmail(email);

            if (patient != null) {
                response.put("patient", patient);
                return ResponseEntity.ok(response);
            }
            response.put("message", "Paciente não encontrado.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("message", "Erro ao processar token.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // --- Método Auxiliar para conversão de DTO ---
    private List<AppointmentDTO> convertToDTOList(List<Appointment> appointments) {
        return appointments.stream().map(app -> new AppointmentDTO(
                app.getId(),
                app.getDoctor().getId(),
                app.getDoctor().getName(),
                app.getPatient().getId(),
                app.getPatient().getName(),
                app.getPatient().getEmail(),
                app.getPatient().getPhone(),
                app.getPatient().getAddress(),
                app.getAppointmentTime(),
                app.getStatus()
        )).collect(Collectors.toList());
    }
}