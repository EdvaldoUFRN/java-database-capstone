package com.project.back_end.repo;

import com.project.back_end.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Interface de repositório para a entidade Patient.
 * Fornece operações de banco de dados para pacientes.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // 1. findByEmail:
    // Encontra um paciente pelo endereço de e-mail exato.
    // Retorna um objeto Patient ou null se não for encontrado.
    Patient findByEmail(String email);

    // 2. findByEmailOrPhone:
    // Encontra um paciente usando e-mail OU número de telefone.
    // Útil para validações de cadastro duplicado ou busca flexível.
    Patient findByEmailOrPhone(String email, String phone);

}