package com.practica.procesamiento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.practica.procesamiento.model.Prompt;
import com.practica.procesamiento.model.Trabajo;
import com.practica.procesamiento.repository.PromptRepository;
import com.practica.procesamiento.repository.RespuestaRepository;
import com.practica.procesamiento.repository.TrabajoRepository;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProcesamientoTests {
    private static final String RESPUESTA_OK = """
            {"output":[
              {"type":"reasoning","summary":[]},
              {"type":"message","content":[{"type":"output_text","text":"Un índice acelera las búsquedas."}]}
            ]}""";

    private static HttpServer openai;
    private static volatile int codigo;
    private static volatile String cuerpo;
    private static volatile String autorizacionRecibida;
    private static volatile String peticionRecibida;

    @Autowired private MockMvc mvc;
    @Autowired private TrabajoRepository trabajos;
    @Autowired private PromptRepository prompts;
    @Autowired private RespuestaRepository respuestas;

    private Trabajo trabajo;
    private Prompt primero;
    private Prompt segundo;

    @DynamicPropertySource
    static void arrancarOpenAISimulado(DynamicPropertyRegistry registro) throws IOException {
        openai = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        openai.createContext("/v1/responses", intercambio -> {
            autorizacionRecibida = intercambio.getRequestHeaders().getFirst("Authorization");
            peticionRecibida = new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] datos = cuerpo.getBytes(StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().set("Content-Type", "application/json");
            intercambio.sendResponseHeaders(codigo, datos.length);
            intercambio.getResponseBody().write(datos);
            intercambio.close();
        });
        openai.start();
        registro.add("openai.url", () -> "http://localhost:" + openai.getAddress().getPort() + "/v1/responses");
        registro.add("openai.model", () -> "modelo-de-prueba");
        registro.add("openai.api-key", () -> "clave-de-prueba");
    }

    @AfterAll
    static void pararOpenAISimulado() {
        openai.stop(0);
    }

    @BeforeEach
    void prepararDatos() {
        respuestas.deleteAll();
        prompts.deleteAll();
        trabajos.deleteAll();
        codigo = 200;
        cuerpo = RESPUESTA_OK;
        peticionRecibida = null;

        trabajo = new Trabajo();
        trabajo.setNombre("preguntas.csv");
        trabajos.save(trabajo);
        primero = guardarPrompt("¿Qué es un índice?");
        segundo = guardarPrompt("¿Qué es Spring?");
    }

    private Prompt guardarPrompt(String texto) {
        Prompt prompt = new Prompt();
        prompt.setTexto(texto);
        prompt.setTrabajo(trabajo);
        return prompts.save(prompt);
    }

    private String estado(Prompt prompt) {
        return prompts.findById(prompt.getId()).orElseThrow().getEstado();
    }

    @Test
    void consultaTrabajosYPrompts() throws Exception {
        mvc.perform(get("/trabajos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("preguntas.csv"));
        mvc.perform(get("/trabajos/{id}", trabajo.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        mvc.perform(get("/trabajos/{id}/prompts", trabajo.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].texto").value("¿Qué es un índice?"))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/prompts", "/respuestas", "/progreso"})
    void unTrabajoInexistenteDevuelve404(String ruta) throws Exception {
        mvc.perform(get("/trabajos/999999" + ruta)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void pruebaOpenAIDevuelveElTextoGenerado() throws Exception {
        mvc.perform(post("/procesamiento/prueba-openai").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prompt\":\"¿Qué es un índice?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.respuesta").value("Un índice acelera las búsquedas."));

        assertEquals("Bearer clave-de-prueba", autorizacionRecibida);
        assertTrue(peticionRecibida.contains("\"model\":\"modelo-de-prueba\""), peticionRecibida);
        assertTrue(peticionRecibida.contains("\"input\":\"¿Qué es un índice?\""), peticionRecibida);
    }

    @Test
    void pruebaOpenAISinPromptDevuelve400SinLlamarAOpenAI() throws Exception {
        mvc.perform(post("/procesamiento/prueba-openai").contentType(MediaType.APPLICATION_JSON)
                .content("{\"prompt\":\" \"}")).andExpect(status().isBadRequest());
        assertEquals(null, peticionRecibida);
    }

    @ParameterizedTest
    @ValueSource(ints = {401, 429, 500})
    void unErrorDeOpenAIDevuelve502ConSuCodigo(int codigoOpenAI) throws Exception {
        codigo = codigoOpenAI;
        cuerpo = "{\"error\":{\"message\":\"detalle interno\"}}";
        mvc.perform(post("/procesamiento/prueba-openai").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prompt\":\"hola\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("OpenAI ha respondido con el codigo " + codigoOpenAI));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"output\":[]}", "esto no es json"})
    void unaRespuestaSinTextoDevuelve502(String respuesta) throws Exception {
        cuerpo = respuesta;
        mvc.perform(post("/procesamiento/prueba-openai").contentType(MediaType.APPLICATION_JSON)
                .content("{\"prompt\":\"hola\"}")).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void procesarGuardaLaRespuestaEnSuPromptYNoTocaElOtro() throws Exception {
        mvc.perform(post("/procesamiento/prompts/{id}", segundo.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.promptId").value(segundo.getId()))
                .andExpect(jsonPath("$.contenido").value("Un índice acelera las búsquedas."));

        assertTrue(peticionRecibida.contains("¿Qué es Spring?"), peticionRecibida);
        assertEquals("COMPLETADO", estado(segundo));
        assertEquals("PENDIENTE", estado(primero));
        mvc.perform(get("/trabajos/{id}/respuestas", trabajo.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].promptId").value(segundo.getId()))
                .andExpect(jsonPath("$[0].contenido").value("Un índice acelera las búsquedas."));
        mvc.perform(get("/trabajos/{id}/progreso", trabajo.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.pendientes").value(1))
                .andExpect(jsonPath("$.procesando").value(0))
                .andExpect(jsonPath("$.completados").value(1))
                .andExpect(jsonPath("$.errores").value(0));
    }

    @Test
    void unPromptCompletadoNoSeVuelveAEnviar() throws Exception {
        mvc.perform(post("/procesamiento/prompts/{id}", primero.getId())).andExpect(status().isOk());
        peticionRecibida = null;

        mvc.perform(post("/procesamiento/prompts/{id}", primero.getId())).andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").isNotEmpty());
        assertEquals(null, peticionRecibida);
        assertEquals(1, respuestas.count());
    }

    @Test
    void siOpenAIFallaElPromptQuedaEnErrorYSePuedeReintentar() throws Exception {
        codigo = 500;
        mvc.perform(post("/procesamiento/prompts/{id}", primero.getId())).andExpect(status().isBadGateway());
        assertEquals("ERROR", estado(primero));
        assertEquals(0, respuestas.count());

        codigo = 200;
        mvc.perform(post("/procesamiento/prompts/{id}", primero.getId())).andExpect(status().isOk());
        assertEquals("COMPLETADO", estado(primero));
    }

    @Test
    void procesarUnPromptInexistenteDevuelve404() throws Exception {
        mvc.perform(post("/procesamiento/prompts/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }
}
