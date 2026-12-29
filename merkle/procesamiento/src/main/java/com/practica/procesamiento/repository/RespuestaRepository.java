package com.practica.procesamiento.repository;

import com.practica.procesamiento.model.Respuesta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
    List<Respuesta> findByPromptTrabajoIdOrderByPrompt_Id(Long trabajoId);
}
