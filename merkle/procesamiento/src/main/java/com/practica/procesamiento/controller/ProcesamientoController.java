package com.practica.procesamiento.controller;

import com.practica.procesamiento.model.Respuesta;
import com.practica.procesamiento.service.OpenAIService;
import com.practica.procesamiento.service.ProcesamientoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/procesamiento")
public class ProcesamientoController {
    public record Pregunta(@NotBlank String prompt) {}

    private final OpenAIService openai;
    private final ProcesamientoService procesamiento;

    public ProcesamientoController(OpenAIService openai, ProcesamientoService procesamiento) {
        this.openai = openai;
        this.procesamiento = procesamiento;
    }

    @PostMapping("/prueba-openai")
    public Map<String, String> pruebaOpenAI(@Valid @RequestBody Pregunta pregunta) {
        return Map.of("respuesta", openai.generar(pregunta.prompt()));
    }

    @PostMapping("/prompts/{id}")
    public Respuesta procesarPrompt(@PathVariable Long id) {
        return procesamiento.procesarPrompt(id);
    }
}
