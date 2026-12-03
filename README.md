# GigMap Backend

Backend de GigMap como monorepo Maven multi-módulo. El monolito original se
está dividiendo por etapas: el Sprint 1 extrajo `analytics` y `notifications` y
añadió un gateway para clientes externos; el Sprint 2 extrae `iam`.

## Módulos

| Módulo | Descripción | Puerto |
|---|---|---|
| `common` | Kernel compartido, seguridad JWT y configuración transversal | librería |
| `monolith` | Contextos aún no extraídos | 8081 |
| `iam-service` | Registro, inicio de sesión, usuarios y artistas | 8084 |
| `analytics-service` | Captura y consulta de eventos de analítica | 8082 |
| `notifications-service` | Tokens de dispositivo y notificaciones push | 8083 |
| `gateway` | Spring Cloud Gateway MVC, entrada de clientes externos | 8080 |

El gateway enruta:

- `/api/v1/auth/**`, `/api/v1/users/**` y `/api/v1/artists/**` → `iam-service`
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
   curl http://localhost:8080/api/v1/auth/login ...
   ```

La primera inicialización crea una base por servicio en el contenedor
PostgreSQL: `gigmap_monolith`, `gigmap_iam`, `gigmap_analytics` y
`gigmap_notifications`.
Los datos locales arrancan vacíos y JPA crea el esquema con
`ddl-auto=update`.

Un volumen creado antes de extraer `iam` no contiene `gigmap_iam` y conserva las
claves foráneas hacia `users`. Usa un volumen nuevo
(`docker compose -p <nombre> up -d --build`) o recréalo con
`docker compose down -v`, que borra los datos locales.

## Build y tests

```bash
mvn clean verify
```

El build compila los seis módulos y ejecuta las pruebas del monolito, de
`iam-service` (incluidos sus escenarios Cucumber) y del servicio de
notificaciones con H2 en memoria. El pipeline de GitHub Actions
(`.github/workflows/ci.yml`) ejecuta el mismo comando.

## Configuración

Nada de credenciales en `application.properties`. Cada servicio lee:

| Variable | Uso |
|---|---|
| `DB_URL` | JDBC URL de su base |
| `DB_USERNAME`, `DB_PASSWORD` | Credenciales de PostgreSQL |
| `JWT_SECRET`, `JWT_EXPIRATION` | Firma y vigencia del JWT |
| `SERVER_PORT` | Puerto HTTP del servicio |
| `ANALYTICS_SERVICE_URL` | URL interna de analytics (iam) |
| `IAM_SERVICE_URL` | URL interna de iam (monolito) |
| `NOTIFICATIONS_SERVICE_URL` | URL interna de notifications (monolito) |
| `FIREBASE_CREDENTIALS_PATH` | Ruta del JSON de Firebase (notifications) |

## Estructura

```
common/                 kernel compartido y seguridad
monolith/               contextos pendientes de extracción
iam-service/            servicio de identidad y usuarios
analytics-service/      servicio de analítica
notifications-service/  servicio de notificaciones
gateway/                gateway MVC
docker/postgres/        script de creación de bases
docs/adr/               decisiones de arquitectura
secrets/                cuenta de servicio de Firebase (no versionada)
```

Las decisiones de arquitectura están documentadas en
[`docs/adr/0001-sprint-1-microservices-extraction.md`](docs/adr/0001-sprint-1-microservices-extraction.md)
y [`docs/adr/0002-iam-service-extraction.md`](docs/adr/0002-iam-service-extraction.md).
