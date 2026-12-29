package com.practica.procesamiento.service;

import com.practica.procesamiento.exception.OpenAIException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class OpenAIService {
    private final RestTemplate http;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String clave;
    private final String modelo;
    private final String url;

    public OpenAIService(@Value("${openai.api-key}") String clave,
                         @Value("${openai.model}") String modelo,
                         @Value("${openai.url}") String url) {
        this.clave = clave;
        this.modelo = modelo;
        this.url = url;
        SimpleClientHttpRequestFactory conexion = new SimpleClientHttpRequestFactory();
        conexion.setConnectTimeout(10_000);
        conexion.setReadTimeout(120_000);
        this.http = new RestTemplate(conexion);
    }

    public String generar(String prompt) {
        if (clave.isBlank())
            throw new OpenAIException("Falta la variable de entorno OPENAI_API_KEY", null);

        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setContentType(MediaType.APPLICATION_JSON);
        cabeceras.setBearerAuth(clave);
        var peticion = new HttpEntity<>(Map.of("model", modelo, "input", prompt), cabeceras);
        try {
            return extraerTexto(http.postForObject(url, peticion, String.class));
        } catch (HttpStatusCodeException ex) {
            throw new OpenAIException("OpenAI ha respondido con el codigo " + ex.getStatusCode().value(), ex);
        } catch (RestClientException ex) {
            throw new OpenAIException("No se pudo conectar con OpenAI", ex);
        } catch (JacksonException ex) {
            throw new OpenAIException("OpenAI ha devuelto un JSON no valido", ex);
        }
    }

    private String extraerTexto(String json) {
        StringBuilder texto = new StringBuilder();
        for (JsonNode salida : mapper.readTree(json == null ? "" : json).path("output")) {
            if (!"message".equals(salida.path("type").asString())) continue;
            for (JsonNode parte : salida.path("content")) {
                if ("output_text".equals(parte.path("type").asString()))
                    texto.append(parte.path("text").asString()).append("\n");
            }
        }
        if (texto.toString().isBlank())
            throw new OpenAIException("La respuesta de OpenAI no contiene texto", null);
        return texto.toString().trim();
    }
}
