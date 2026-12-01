# GigMap Backend

Backend de GigMap como monorepo Maven multi-módulo. El monolito original se
está dividiendo por etapas; el Sprint 1 extrae los contextos `analytics` y
`notifications` a servicios independientes y añade un gateway para clientes
externos.

## Módulos

| Módulo | Descripción | Puerto |
|---|---|---|
| `common` | Kernel compartido, seguridad JWT y configuración transversal | librería |
| `monolith` | Contextos aún no extraídos | 8081 |
| `analytics-service` | Captura y consulta de eventos de analítica | 8082 |
| `notifications-service` | Tokens de dispositivo y notificaciones push | 8083 |
| `gateway` | Spring Cloud Gateway MVC, entrada de clientes externos | 8080 |

El gateway enruta:

- `/api/v1/analytics/**` → `analytics-service`
- `/api/v1/notifications/**`, `/api/v1/device_tokens/**` y
  `/api/v1/device-tokens/**` → `notifications-service`
- resto de `/api/v1/**` → `monolith`

Las llamadas internas entre servicios van directas a la URL del servicio, no
pasan por el gateway.

## Requisitos

- JDK 17+
- Maven 3.9+
- Docker y Docker Compose (para el despliegue local)

## Ejecución local con Docker Compose

1. Copia el archivo de variables de entorno:

   ```bash
   cp .env.example .env
   ```

2. Edita `.env` con credenciales locales. `JWT_SECRET` debe coincidir con el
   secreto usado para emitir los tokens.

3. (Opcional) Coloca la cuenta de servicio de Firebase en
   `secrets/firebase-service-account.json`. Si no existe, el servicio de
   notificaciones arranca y omite el envío de push.

4. Levanta todo:

   ```bash
   docker compose up -d --build
   ```

5. Comprueba:

   ```bash
   curl http://localhost:8080/actuator/health
   curl http://localhost:8081/api/v1/auth/login ...
   ```

La primera inicialización crea una base por servicio en el contenedor
PostgreSQL: `gigmap_monolith`, `gigmap_analytics` y `gigmap_notifications`.
Los datos locales arrancan vacíos y JPA crea el esquema con
`ddl-auto=update`.

## Build y tests

```bash
mvn clean verify
```

El build compila los cinco módulos y ejecuta las pruebas del monolito y del
servicio de notificaciones con H2 en memoria. El pipeline de GitHub Actions
(`.github/workflows/ci.yml`) ejecuta el mismo comando.

## Configuración

Nada de credenciales en `application.properties`. Cada servicio lee:

| Variable | Uso |
|---|---|
| `DB_URL` | JDBC URL de su base |
| `DB_USERNAME`, `DB_PASSWORD` | Credenciales de PostgreSQL |
| `JWT_SECRET`, `JWT_EXPIRATION` | Firma y vigencia del JWT |
| `SERVER_PORT` | Puerto HTTP del servicio |
| `ANALYTICS_SERVICE_URL` | URL interna de analytics (monolito) |
| `NOTIFICATIONS_SERVICE_URL` | URL interna de notifications (monolito) |
| `FIREBASE_CREDENTIALS_PATH` | Ruta del JSON de Firebase (notifications) |

## Estructura

```
common/                 kernel compartido y seguridad
monolith/               contextos pendientes de extracción
analytics-service/      servicio de analítica
notifications-service/  servicio de notificaciones
gateway/                gateway MVC
docker/postgres/        script de creación de bases
docs/adr/               decisiones de arquitectura
secrets/                cuenta de servicio de Firebase (no versionada)
```

La decisión de arquitectura del Sprint 1 está documentada en
[`docs/adr/0001-sprint-1-microservices-extraction.md`](docs/adr/0001-sprint-1-microservices-extraction.md).
