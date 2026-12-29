# merkle

Backend Spring Boot que importa un CSV de prompts, los guarda en Oracle, los envía a OpenAI y guarda cada respuesta asociada a su prompt.

## Arranque

Hace falta Docker y un JDK 17 o superior (con `JAVA_HOME` apuntando a él).

1. Arrancar Oracle XE desde la raíz del repositorio. La primera vez tarda unos minutos; está listo cuando `docker logs oracle_merkle` muestra `DATABASE IS READY TO USE!`.

   ```powershell
   docker compose -f docker-compose-oracle.yml up -d
   ```

2. Definir la clave de OpenAI en la misma terminal. **Nunca se escribe en el código ni se sube a Git.**

   ```powershell
   $env:OPENAI_API_KEY = "la-clave"
   ```

3. Arrancar la aplicación desde `merkle/procesamiento`. Queda en `http://localhost:8080`.

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

En Eclipse, la clave se define en *Run Configurations > Environment*.

| Conexión Oracle | Valor |
|---|---|
| Servicio y puerto | `XEPDB1`, 1521 |
| Usuario / contraseña | `alumno` / `Alumno123!` (solo desarrollo local) |

El modelo se puede cambiar con la variable `OPENAI_MODEL`.

## Odoo (ERP-CRM)

En un equipo con poca memoria, parar antes Oracle (`docker stop oracle_merkle`). La primera vez, desde la raíz del repositorio:

```powershell
docker compose -f docker-compose-odoo.yml run --rm odoo_merkle odoo -d merkle -i contacts,crm --load-language=es_ES --stop-after-init
docker compose -f docker-compose-odoo.yml run --rm odoo_merkle sh -c '/entrypoint.sh odoo shell -d merkle --no-http < /mnt/merkle/configurar_empresa.py'
docker compose -f docker-compose-odoo.yml up -d
```

Las siguientes veces basta con el último comando. Se abre en `http://localhost:8069` con usuario `admin` y contraseña `admin` (solo desarrollo local).

## API

| Ruta | Qué hace |
|---|---|
| `POST /trabajos/importar` | Importa un CSV (campo `file`). 201, o 400 si el CSV es incorrecto |
| `GET /trabajos` y `GET /trabajos/{id}` | Trabajos |
| `GET /trabajos/{id}/prompts` | Prompts y su estado |
| `GET /trabajos/{id}/respuestas` | Respuestas con su `promptId` |
| `GET /trabajos/{id}/progreso` | Recuento de prompts por estado |
| `POST /procesamiento/prueba-openai` | Envía `{"prompt": "..."}` y devuelve el texto, sin guardarlo |
| `POST /procesamiento/prompts/{id}` | Procesa un prompt `PENDIENTE` o `ERROR` y guarda su respuesta. 409 si ya está procesado o en proceso |

Un id inexistente devuelve 404. Un fallo de OpenAI devuelve 502 y deja el prompt en `ERROR`.

## Formato del CSV

UTF-8, con la cabecera `prompt` y un prompt por línea (máximo 4000 bytes). Si alguna línea es incorrecta, no se guarda nada. Ejemplo: `postman/preguntas.csv`.

## Pruebas

- Automáticas, sin Docker ni OpenAI: `.\mvnw.cmd test`
- Manuales: importar `postman/Merkle.postman_collection.json` en Postman y elegir `postman/preguntas.csv` en la petición de importar.
