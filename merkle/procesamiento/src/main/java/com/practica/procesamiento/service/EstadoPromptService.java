package com.practica.procesamiento.service;

import com.practica.procesamiento.exception.PromptNoPendienteException;
import com.practica.procesamiento.exception.RecursoNoEncontradoException;
import com.practica.procesamiento.model.Prompt;
import com.practica.procesamiento.model.Respuesta;
import com.practica.procesamiento.repository.PromptRepository;
import com.practica.procesamiento.repository.RespuestaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadoPromptService {
    private final PromptRepository prompts;
    private final RespuestaRepository respuestas;

    public EstadoPromptService(PromptRepository prompts, RespuestaRepository respuestas) {
        this.prompts = prompts;
        this.respuestas = respuestas;
    }

    @Transactional
    public String reservar(Long id) {
        boolean reservado = prompts.reservar(id) == 1;
        Prompt prompt = buscar(id);
        if (!reservado)
            throw new PromptNoPendienteException("El prompt " + id + " ya esta " + prompt.getEstado());
        return prompt.getTexto();
    }

    @Transactional
    public Respuesta completar(Long id, String contenido) {
        Prompt prompt = buscar(id);
        prompt.setEstado("COMPLETADO");
        Respuesta respuesta = new Respuesta();
        respuesta.setPrompt(prompt);
        respuesta.setContenido(contenido);
        return respuestas.save(respuesta);
    }

    @Transactional
    public void marcarError(Long id) {
        buscar(id).setEstado("ERROR");
    }

    private Prompt buscar(Long id) {
        return prompts.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el prompt " + id));
    }
}
