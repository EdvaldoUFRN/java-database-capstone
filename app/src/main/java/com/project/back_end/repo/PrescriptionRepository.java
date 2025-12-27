package com.project.back_end.repo;

import com.project.back_end.models.Prescription;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Interface de repositório para a entidade Prescription usando MongoDB.
 * Estende MongoRepository para operações em bancos de dados de documentos.
 */
@Repository
public interface PrescriptionRepository extends MongoRepository<Prescription, String> {

    // 1. Extend MongoRepository:
    // Ao estender MongoRepository<Prescription, String>, herdamos métodos para:
    // salvar documentos, deletar, contar e buscar por ID (String no MongoDB).

    // 2. Custom Query Method:
    /**
     * Busca todas as prescrições associadas a um ID de consulta específico.
     * @param appointmentId O identificador da consulta.
     * @return Uma lista de objetos Prescription.
     */
    List<Prescription> findByAppointmentId(Long appointmentId);

}