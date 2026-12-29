# Informe de seguimiento: Sprint 1 (15–22 dic)

**Objetivo:** importar un CSV a Oracle con entorno y repositorio listos.

**Resultado:** no se cumplió en plazo. El 22 de diciembre el código subido no compilaba y la importación estaba vacía. Se completó el 29 de diciembre, dentro del Sprint 2.

## Backlog comprometido y estado a 29 de diciembre

"Terminada" significa hecha, probada e integrada en `develop`. En este sprint no se usaron pull requests; la revisión por ese medio empieza en el Sprint 3.

| ID | Tarea | Estado | Evidencia |
|---|---|---|---|
| SB1.01 | Repositorio, ramas, protección de `main`, README | Terminada | Ramas y README hechos; `main` protegida: solo admite cambios por pull request |
| SB1.02 | Entornos y clave fuera de Git | Terminada | No hay claves en el repositorio; entorno comprobado en un equipo |
| SB1.03 | Proyecto Spring Boot y paquetes | Terminada | Compila |
| SB1.04 | Oracle en Docker | Terminada | Conexión correcta a `XEPDB1` |
| SB1.05 | Entidades | Terminada | Tablas creadas en Oracle, con `UNIQUE` en `id_prompt` de `RESPUESTA` |
| SB1.06 | Repositorios y excepciones | Terminada | Registros guardados y leídos |
| SB1.07 | Lectura del CSV e importación | Terminada | `ImportacionTests`: un CSV incorrecto no guarda nada |
| SB1.08 | `POST /trabajos/importar` | Terminada | 201 con un prompt `PENDIENTE` por fila |
| SB1.09 | Postman y verificación en Oracle | Terminada | `postman/Merkle.postman_collection.json` y consulta en Oracle |
| SB1.10 | Consultas GET (opcional) | Pasó a SB2.01 | Ver Sprint 2 |
| SB1.11 | Tablero en GitHub Projects | Terminada | [Merkle - Tablero SCRUM](https://github.com/users/AngelSR92/projects/1) (público; el equipo puede editarlo) |
| SB1.12 | Odoo en Docker | Terminada | `docker-compose-odoo.yml`; la página de acceso responde |

## Incidencias

| ID | Fecha | Tarea | Tipo | Descripción | Impacto y prioridad | Responsable | Estado y solución |
|---|---|---|---|---|---|---|---|
| INC-01 | 29 dic | SB1.07, SB1.08 | Error técnico | El código de `main` no compilaba: sobraba una llave y `ImportacionService` estaba vacío | Alta: impedía el objetivo del sprint | Todos | Resuelta: importación implementada y probada |
| INC-02 | 29 dic | SB1.04 | Error técnico | La imagen `oracle-free` no ofrece el servicio `XEPDB1` previsto en el plan | Alta: sin conexión a la base de datos | Todos | Resuelta: `docker-compose-oracle.yml` usa `oracle-xe:21` con el usuario `alumno` |
| INC-03 | 29 dic | SB1.01 | Error técnico | `main` y `develop` tenían el proyecto en carpetas distintas | Media: duplicaba el proyecto al integrar | Todos | Resuelta: unificado en `merkle/procesamiento` |

## Indicadores

- Tareas terminadas: 11 de 12.
- Pruebas automáticas de importación superadas: 9 de 9.
- Incidencias: 3 resueltas.
- Retraso respecto al sprint: 7 días.

## Sprint Review

**Fecha:** 29 de diciembre. **Asistentes:** Marta, Nikita, Maria y Angel.

- **Resultado revisado:** importación de un CSV con `POST /trabajos/importar`, datos guardados en Oracle, tablero y Odoo en Docker.
- **Observaciones:** el objetivo se alcanza, pero con 7 días de retraso.

## Retrospective

**Fecha:** 29 de diciembre. **Asistentes:** Marta, Nikita, Maria y Angel.

- **Qué salió bien:** el reparto por bloques estaba claro, nos ayudamos con los bloqueos y Docker nos dio a todos la misma base de datos.
- **Qué salió mal:** el tiempo. Calculamos mal lo que costaba cada tarea y el sprint terminó fuera de plazo.
- **Mejora para el siguiente sprint:** antes de subir a `main` o `develop`, comprobar que `.\mvnw.cmd test` termina bien.
