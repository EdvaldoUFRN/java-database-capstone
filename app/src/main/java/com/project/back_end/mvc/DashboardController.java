package com.project.back_end.mvc;

import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

// 1. Configura a classe como um Controller MVC (retorna visualizações HTML)
@Controller
public class DashboardController {

    // 2. Injeta o serviço que contém a lógica de validação de token
    @Autowired
    private Service service;

    /**
     * 3. Define o método adminDashboard
     * Mapeia solicitações para o painel do administrador.
     */
    @GetMapping("/adminDashboard/{token}")
    public String adminDashboard(@PathVariable String token) {
        // Valida o token para a função "admin"
        Map<String, String> validation = service.validateToken(token, "admin").getBody();
        // Se o mapa de validação estiver vazio, o token é válido
        if (validation.isEmpty()) {
            return "admin/adminDashboard"; // Retorna o template Thymeleaf
        }

        // Se inválido, redireciona para a página inicial/login
        return "redirect:/";
    }

    /**
     * 4. Define o método doctorDashboard
     * Mapeia solicitações para o painel do médico.
     */
    @GetMapping("/doctorDashboard/{token}")
    public String doctorDashboard(@PathVariable String token) {
        // Valida o token para a função "doctor"
        Map<String, String> validation = service.validateToken(token, "doctor").getBody();
        if (validation.isEmpty()) {
            return "doctor/doctorDashboard"; // Retorna o template Thymeleaf
        }

        return "redirect:/";
    }
}