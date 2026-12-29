# Informe de seguimiento: Sprint 2 (22–29 dic)

**Objetivo:** procesar al menos un prompt real con OpenAI, guardar su respuesta asociada al prompt correcto y consultarla por REST.

**Resultado:** cumplido solo en parte. Todo el recorrido funciona con Oracle real y una respuesta de OpenAI simulada. La llamada real falla porque la clave disponible no es válida (INC-04).

## Backlog comprometido y estado a 29 de diciembre

"Terminada" significa hecha, probada e integrada en `develop`. En este sprint no se usaron pull requests; la revisión por ese medio empieza en el Sprint 3.

| ID | Tarea | Estado | Evidencia |
|---|---|---|---|
| SB2.01 | Endpoints de consulta | Terminada | Las cinco rutas GET responden; un id inexistente devuelve 404 |
| SB2.02 | Propiedades `openai.*` y clave por entorno | Terminada | Sin claves en el código |
| SB2.03 | `OpenAIService` | Terminada | Devuelve el texto generado con el servidor simulado |
| SB2.04 | `OpenAIException` y `POST /procesamiento/prueba-openai` | Terminada | Los fallos 401, 429 y 500 lanzan `OpenAIException` |
| SB2.05 | Guardar la respuesta de un prompt | Terminada | Respuesta asociada al prompt correcto en Oracle |
| SB2.06 | Postman y verificación en Oracle | En curso | Verificado con respuesta simulada; falta con OpenAI real |
| SB2.07 | SonarCloud | Pendiente | — |
| SB2.08 | Odoo con la empresa Merkle | Terminada | Empresa Merkle (España, EUR) con Contactos y CRM |

## Incidencias

| ID | Fecha | Tarea | Tipo | Descripción | Impacto y prioridad | Responsable | Estado y solución |
|---|---|---|---|---|---|---|---|
| INC-04 | 29 dic | SB2.03, SB2.06 | Error externo | OpenAI rechaza la clave facilitada: 401 `invalid_api_key` | Alta: impide el objetivo del sprint | Todos | Abierta: pedir una clave válida al profesor y repetir la prueba |

### Por qué no funciona la clave de OpenAI

El programa envía la clave correctamente, pero OpenAI la rechaza con el error 401 `invalid_api_key`. Eso significa que la clave no es válida para OpenAI: puede estar desactivada, caducada o mal copiada. No es un fallo del código, porque el mismo recorrido funciona con un servidor que simula las respuestas de OpenAI.

Para resolverlo basta con una clave válida en la variable de entorno `OPENAI_API_KEY`, sin cambiar el código, y repetir `POST /procesamiento/prueba-openai`.

## Indicadores

- Tareas terminadas: 6 de 8.
- Pruebas automáticas superadas: 26 de 26 (16 del Sprint 2).
- Cinco peticiones simultáneas al mismo prompt: una sola llamada a OpenAI y una sola respuesta.
- Incidencias: 1 abierta.

## Sprint Review

**Fecha:** 29 de diciembre. **Asistentes:** Marta, Nikita, Maria y Angel.

- **Resultado revisado:** consultas REST, procesamiento de un prompt con respuesta simulada, respuesta guardada en Oracle y Odoo con la empresa Merkle.
- **Observaciones:** el objetivo se cumple en parte. Falta repetir la prueba con OpenAI real cuando haya una clave válida. SonarCloud se propone para el Sprint 3.

## Retrospective

**Fecha:** 29 de diciembre. **Asistentes:** Marta, Nikita, Maria y Angel.

- **Qué salió bien:** aprovechamos el proyecto del profesor como punto de partida, las pruebas automáticas detectaron errores pronto y simular OpenAI nos permitió avanzar sin la clave.
- **Qué salió mal:** el tiempo. Coincidió con las fiestas y con lo que quedaba del Sprint 1, así que SonarCloud se quedó sin hacer.
- **Mejora para el siguiente sprint:** comprobar la clave de OpenAI el primer día del sprint, no el último.
