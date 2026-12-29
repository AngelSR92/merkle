package com.practica.procesamiento.service;

import com.practica.procesamiento.model.Respuesta;
import org.springframework.stereotype.Service;

@Service
public class ProcesamientoService {
    private final EstadoPromptService estados;
    private final OpenAIService openai;

    public ProcesamientoService(EstadoPromptService estados, OpenAIService openai) {
        this.estados = estados;
        this.openai = openai;
    }

    public Respuesta procesarPrompt(Long id) {
        String texto = estados.reservar(id);
        try {
            return estados.completar(id, openai.generar(texto));
        } catch (RuntimeException ex) {
            estados.marcarError(id);
            throw ex;
        }
    }
}
