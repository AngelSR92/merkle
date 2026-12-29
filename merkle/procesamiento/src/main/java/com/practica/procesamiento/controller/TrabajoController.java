package com.practica.procesamiento.controller;

import com.practica.procesamiento.model.Progreso;
import com.practica.procesamiento.model.Prompt;
import com.practica.procesamiento.model.Respuesta;
import com.practica.procesamiento.model.Trabajo;
import com.practica.procesamiento.service.ConsultaService;
import com.practica.procesamiento.service.ImportacionService;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/trabajos")
public class TrabajoController {
    private final ImportacionService importacionService;
    private final ConsultaService consultaService;

    public TrabajoController(ImportacionService importacionService, ConsultaService consultaService) {
        this.importacionService = importacionService;
        this.consultaService = consultaService;
    }

    @PostMapping("/importar")
    public ResponseEntity<Trabajo> importar(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(importacionService.importar(file));
    }

    @GetMapping
    public List<Trabajo> trabajos() {
        return consultaService.trabajos();
    }

    @GetMapping("/{id}")
    public Trabajo trabajo(@PathVariable Long id) {
        return consultaService.trabajo(id);
    }

    @GetMapping("/{id}/prompts")
    public List<Prompt> prompts(@PathVariable Long id) {
        return consultaService.prompts(id);
    }

    @GetMapping("/{id}/respuestas")
    public List<Respuesta> respuestas(@PathVariable Long id) {
        return consultaService.respuestas(id);
    }

    @GetMapping("/{id}/progreso")
    public Progreso progreso(@PathVariable Long id) {
        return consultaService.progreso(id);
    }
}
