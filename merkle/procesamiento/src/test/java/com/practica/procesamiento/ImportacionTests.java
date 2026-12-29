package com.practica.procesamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.practica.procesamiento.model.Prompt;
import com.practica.procesamiento.repository.PromptRepository;
import com.practica.procesamiento.repository.TrabajoRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ImportacionTests {
    @Autowired private MockMvc mvc;
    @Autowired private TrabajoRepository trabajos;
    @Autowired private PromptRepository prompts;

    private ResultActions importar(byte[] contenido) throws Exception {
        return mvc.perform(multipart("/trabajos/importar")
                .file(new MockMultipartFile("file", "preguntas.csv", "text/csv", contenido)));
    }

    private List<String> textos() {
        return prompts.findAll().stream().map(Prompt::getTexto).toList();
    }

    @Test
    void creaUnTrabajoPendienteConUnPromptPendientePorFila() throws Exception {
        importar("prompt\n¿Qué es Oracle?\n¿Qué es Spring?\n".getBytes(StandardCharsets.UTF_8))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("preguntas.csv"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        assertEquals(1, trabajos.count());
        assertEquals(List.of("¿Qué es Oracle?", "¿Qué es Spring?"), textos());
        assertEquals(List.of("PENDIENTE", "PENDIENTE"),
                prompts.findAll().stream().map(Prompt::getEstado).toList());
    }

    @Test
    void aceptaElFormatoDeExcelConBomLineasEnBlancoYComillas() throws Exception {
        importar("\uFEFFPrompt\r\n\"Di \"\"hola\"\"; y adiós\"\r\n\r\n".getBytes(StandardCharsets.UTF_8))
                .andExpect(status().isCreated());

        assertEquals(List.of("Di \"hola\"; y adiós"), textos());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "nombre;precio\nMonitor;10\n",
            "prompt\n\n",
            "prompt\nVálida\n\"\"\n",
            "prompt\nVálida\n\"sin cerrar\n"
    })
    void unCsvIncorrectoDevuelve400YNoGuardaNada(String csv) throws Exception {
        comprobarRechazo(csv.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void unPromptQueNoCabeEnOracleSeRechaza() throws Exception {
        comprobarRechazo(("prompt\nVálida\n" + "ñ".repeat(2001) + "\n").getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void unFicheroQueNoEsUtf8SeRechaza() throws Exception {
        comprobarRechazo("prompt\n¿Qué es Oracle?\n".getBytes(StandardCharsets.ISO_8859_1));
    }

    private void comprobarRechazo(byte[] csv) throws Exception {
        importar(csv).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").isNotEmpty());
        assertEquals(0, trabajos.count());
        assertEquals(0, prompts.count());
    }
}
