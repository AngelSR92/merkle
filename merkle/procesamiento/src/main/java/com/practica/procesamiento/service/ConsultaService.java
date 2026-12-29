package com.practica.procesamiento.service;

import com.practica.procesamiento.exception.RecursoNoEncontradoException;
import com.practica.procesamiento.model.Progreso;
import com.practica.procesamiento.model.Prompt;
import com.practica.procesamiento.model.Respuesta;
import com.practica.procesamiento.model.Trabajo;
import com.practica.procesamiento.repository.PromptRepository;
import com.practica.procesamiento.repository.RespuestaRepository;
import com.practica.procesamiento.repository.TrabajoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ConsultaService {
    private final TrabajoRepository trabajos;
    private final PromptRepository prompts;
    private final RespuestaRepository respuestas;

    public ConsultaService(TrabajoRepository trabajos, PromptRepository prompts, RespuestaRepository respuestas) {
        this.trabajos = trabajos;
        this.prompts = prompts;
        this.respuestas = respuestas;
    }

    public List<Trabajo> trabajos() {
        return trabajos.findAll(Sort.by("id"));
    }

    public Trabajo trabajo(Long id) {
        return trabajos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el trabajo " + id));
    }

    public List<Prompt> prompts(Long trabajoId) {
        trabajo(trabajoId);
        return prompts.findByTrabajoIdOrderById(trabajoId);
    }

    public List<Respuesta> respuestas(Long trabajoId) {
        trabajo(trabajoId);
        return respuestas.findByPromptTrabajoIdOrderByPrompt_Id(trabajoId);
    }

    public Progreso progreso(Long trabajoId) {
        trabajo(trabajoId);
        long pendientes = prompts.countByTrabajoIdAndEstado(trabajoId, "PENDIENTE");
        long procesando = prompts.countByTrabajoIdAndEstado(trabajoId, "PROCESANDO");
        long completados = prompts.countByTrabajoIdAndEstado(trabajoId, "COMPLETADO");
        long errores = prompts.countByTrabajoIdAndEstado(trabajoId, "ERROR");
        return new Progreso(pendientes + procesando + completados + errores,
                pendientes, procesando, completados, errores);
    }
}
