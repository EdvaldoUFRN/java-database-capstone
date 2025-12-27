package com.project.back_end.controllers;

import com.project.back_end.models.Admin;
import com.project.back_end.services.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador responsável pelas operações de administração.
 * Gerencia o endpoint de login para usuários com perfil de Admin.
 */
@RestController
@RequestMapping("${api.path}" + "admin")
public class AdminController {

    private final Service service;

    // 2. Autowire Service Dependency:
    // Injeção de dependência via construtor para garantir que o Controller tenha acesso à lógica de negócio.
    @Autowired
    public AdminController(Service service) {
        this.service = service;
    }

    // 3. Define the adminLogin Method:
    /**
     * Endpoint para autenticação de administradores.
     * @param admin Objeto contendo username e password enviado no corpo da requisição (JSON).
     * @return ResponseEntity contendo o Token JWT em caso de sucesso ou mensagem de erro em caso de falha.
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> adminLogin(@RequestBody Admin admin) {
        // Delega a lógica de autenticação para o método validateAdmin da classe Service
        return service.validateAdmin(admin);
    }
}