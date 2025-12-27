package com.project.back_end.services;

import com.project.back_end.models.Appointment;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final TokenService tokenService;

    // 2. Injeção de Dependências via Construtor
    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository,
                              TokenService tokenService) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.tokenService = tokenService;
    }

    // 4. Método para Reservar Agendamento
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            // Log para ver o que está a chegar do Front-end
            System.out.println("Tentando agendar para: " + appointment.getAppointmentTime());
            System.out.println("ID Médico: " + appointment.getDoctor().getId());

            boolean jaOcupado = appointmentRepository.existsByDoctorIdAndAppointmentTime(
                    appointment.getDoctor().getId(),
                    appointment.getAppointmentTime()
            );

            if (jaOcupado) {
                System.err.println("⚠️ Validação falhou: Horário já existe no banco!");
                return 0;
            }

            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            // ESTA LINHA É CRUCIAL: Ela vai dizer se o erro é de fuso horário,
            // de chave estrangeira ou de conexão.
            e.printStackTrace();
            return 0;
        }
    }

    // 5. Método para Atualizar Agendamento
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {
        Map<String, String> response = new HashMap<>();

        Optional<Appointment> existingAppointment = appointmentRepository.findById(appointment.getId());
        if (existingAppointment.isEmpty()) {
            response.put("message", "Agendamento não encontrado.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Aqui você chamaria a validação extra se necessário
        try {
            appointmentRepository.save(appointment);
            response.put("message", "Agendamento atualizado com sucesso.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Erro ao atualizar agendamento.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 6. Método para Cancelar Agendamento
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {
        Map<String, String> response = new HashMap<>();
        Long patientIdFromToken = Long.parseLong(tokenService.extractId(token));

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);

        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();

            // Verifica se o paciente que está cancelando é o dono do agendamento
            if (appointment.getPatient().getId().equals(patientIdFromToken)) {
                appointmentRepository.delete(appointment);
                response.put("message", "Agendamento cancelado com sucesso.");
                return ResponseEntity.ok(response);
            } else {
                response.put("message", "Não autorizado a cancelar este agendamento.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        }

        response.put("message", "Agendamento não encontrado.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // 7. Método para Buscar Agendamentos
    @Transactional(readOnly = true)
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {
        Map<String, Object> response = new HashMap<>();
        Long doctorId = Long.parseLong(tokenService.extractId(token));

        // Define o início e fim do dia para a busca
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);

        // Filtra pelo nome do paciente se o parâmetro pname for enviado
        if (pname != null && !pname.isEmpty()) {
            appointments = appointments.stream()
                    .filter(a -> a.getPatient().getName().toLowerCase().contains(pname.toLowerCase()))
                    .collect(Collectors.toList());
        }

        response.put("appointments", appointments);
        return response;
    }

    // 8. Método para Mudar Status
    @Transactional
    public void changeStatus(int status, long id) {
        appointmentRepository.updateStatus(status, id);
    }
}