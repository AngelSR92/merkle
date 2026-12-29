package com.practica.procesamiento.repository;

import com.practica.procesamiento.model.Prompt;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PromptRepository extends JpaRepository<Prompt, Long> {
    List<Prompt> findByTrabajoIdOrderById(Long trabajoId);

    long countByTrabajoIdAndEstado(Long trabajoId, String estado);

    @Modifying(clearAutomatically = true)
    @Query("update Prompt p set p.estado = 'PROCESANDO' "
         + "where p.id = :id and p.estado in ('PENDIENTE', 'ERROR')")
    int reservar(@Param("id") Long id);
}
