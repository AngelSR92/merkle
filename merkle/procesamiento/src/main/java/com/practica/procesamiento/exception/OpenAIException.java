package com.practica.procesamiento.exception;

public class OpenAIException extends RuntimeException {
    public OpenAIException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
