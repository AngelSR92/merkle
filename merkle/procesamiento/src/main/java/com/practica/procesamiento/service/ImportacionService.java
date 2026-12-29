package com.practica.procesamiento.service;

import com.practica.procesamiento.exception.CsvInvalidoException;
import com.practica.procesamiento.model.Prompt;
import com.practica.procesamiento.model.Trabajo;
import com.practica.procesamiento.repository.PromptRepository;
import com.practica.procesamiento.repository.TrabajoRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImportacionService {
    private static final String CABECERA = "prompt";
    private static final int MAX_BYTES = 4000;

    private final TrabajoRepository trabajos;
    private final PromptRepository prompts;

    public ImportacionService(TrabajoRepository trabajos, PromptRepository prompts) {
        this.trabajos = trabajos;
        this.prompts = prompts;
    }

    @Transactional
    public Trabajo importar(MultipartFile fichero) {
        List<String> textos = leer(fichero);

        Trabajo trabajo = new Trabajo();
        trabajo.setNombre(fichero.getOriginalFilename());
        trabajos.save(trabajo);
        for (String texto : textos) {
            Prompt prompt = new Prompt();
            prompt.setTexto(texto);
            prompt.setTrabajo(trabajo);
            prompts.save(prompt);
        }
        return trabajo;
    }

    private List<String> leer(MultipartFile fichero) {
        List<String> textos = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                fichero.getInputStream(), StandardCharsets.UTF_8.newDecoder()))) {
            String cabecera = br.readLine();
            if (cabecera != null && cabecera.startsWith("\uFEFF"))
                cabecera = cabecera.substring(1);
            if (cabecera == null || !cabecera.trim().equalsIgnoreCase(CABECERA))
                throw new CsvInvalidoException("Cabecera esperada: " + CABECERA);

            String linea;
            int num = 1;
            while ((linea = br.readLine()) != null) {
                num++;
                if (!linea.isBlank())
                    textos.add(leerFila(linea.trim(), num));
            }
        } catch (IOException ex) {
            throw new CsvInvalidoException("No se pudo leer el fichero: debe ser un CSV en UTF-8");
        }
        if (textos.isEmpty())
            throw new CsvInvalidoException("El CSV no contiene ningun prompt");
        return textos;
    }

    private String leerFila(String fila, int num) {
        String texto = fila;
        if (fila.startsWith("\"")) {
            if (!fila.matches("\"([^\"]|\"\")*+\""))
                throw new CsvInvalidoException("Linea " + num + ": comillas sin cerrar");
            texto = fila.substring(1, fila.length() - 1).replace("\"\"", "\"").trim();
        }
        if (texto.isEmpty())
            throw new CsvInvalidoException("Linea " + num + ": prompt vacio");
        if (texto.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES)
            throw new CsvInvalidoException("Linea " + num + ": el prompt supera " + MAX_BYTES + " bytes");
        return texto;
    }
}
