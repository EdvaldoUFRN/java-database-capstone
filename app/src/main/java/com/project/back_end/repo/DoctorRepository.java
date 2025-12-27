package com.project.back_end.repo;

import com.project.back_end.models.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // 1. findByEmail: Busca um médico pelo e-mail exato.
    Doctor findByEmail(String email);

    // 2. findByNameLike: Busca por correspondência parcial de nome.
    // O uso do CONCAT permite que o usuário passe apenas "Silva" e o SQL busque "%Silva%".
    @Query("SELECT d FROM Doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")
    List<Doctor> findByNameLike(@Param("name") String name);

    // 3. findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase:
    // Filtro avançado por nome e especialidade ignorando maiúsculas/minúsculas.
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "AND LOWER(d.specialty) = LOWER(:specialty)")
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(
            @Param("name") String name,
            @Param("specialty") String specialty);

    // 4. findBySpecialtyIgnoreCase: Busca médicos por especialidade ignorando case.
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);
}