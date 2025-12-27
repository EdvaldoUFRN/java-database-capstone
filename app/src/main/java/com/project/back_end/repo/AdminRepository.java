package com.project.back_end.repo;

import com.project.back_end.models.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Interface de repositório para a entidade Admin.
 * Fornece métodos para operações CRUD e consultas personalizadas.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    // 1. Extend JpaRepository:
    // Ao estender JpaRepository<Admin, Long>, esta interface herda métodos como:
    // save(), findAll(), findById(), deleteById(), etc.

    // 2. Custom Query Method:
    /**
     * Busca um administrador pelo seu nome de usuário.
     * * @param username O nome de usuário para pesquisa.
     * @return O objeto Admin se encontrado, ou null caso contrário.
     */
    Admin findByUsername(String username);

}