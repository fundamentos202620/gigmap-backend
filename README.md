# GigMap Backend

Backend de GigMap como monorepo Maven multi-módulo. El monolito original se
dividió por etapas: el Sprint 1 extrajo `analytics` y `notifications` y
añadió un gateway para clientes externos; el Sprint 2 extrajo `iam` y
`concerts`; el Sprint 3, `communities` y
`connections`; el Sprint 4 extrajo `relatedevents` y retiró el monolito.

## Módulos

| Módulo | Descripción | Puerto |
|---|---|---|
| `common` | Kernel compartido, seguridad JWT y configuración transversal | librería |
| `iam-service` | Registro, inicio de sesión, usuarios y artistas | 8084 |
| `concerts-service` | Conciertos, asistentes y recordatorios | 8085 |
| `communities-service` | Comunidades, foros y publicaciones | 8086 |
| `connections-service` | Conexiones entre fans | 8087 |
| `relatedevents-service` | Eventos asociados a un concierto y sus participantes | 8088 |
| `analytics-service` | Captura y consulta de eventos de analítica | 8082 |
| `notifications-service` | Tokens de dispositivo y notificaciones push | 8083 |
| `gateway` | Spring Cloud Gateway MVC, entrada de clientes externos | 8080 |

El gateway enruta:

- `/api/v1/auth/**`, `/api/v1/users/**` y `/api/v1/artists/**` → `iam-service`
- `/api/v1/concerts/**` → `concerts-service`
- `/api/v1/communities/**`, `/api/v1/forums/**` y `/api/v1/posts/**` → `communities-service`
- `/api/v1/connections/**` → `connections-service`
- `/api/v1/related-events/**` → `relatedevents-service`
- `/api/v1/analytics/**` → `analytics-service`
- `/api/v1/notifications/**`, `/api/v1/device_tokens/**` y
  `/api/v1/device-tokens/**` → `notifications-service`

Las demás rutas, incluida `/api/v1/internal/**`, responden 404.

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
PostgreSQL: `gigmap_iam`, `gigmap_concerts`, `gigmap_communities`,
`gigmap_connections`, `gigmap_relatedevents`, `gigmap_analytics` y
`gigmap_notifications`.
Los datos locales arrancan vacíos y JPA crea el esquema con
`ddl-auto=update`.

Un volumen creado antes de extraer un servicio no contiene su base, y puede
conservar claves foráneas hacia tablas que ya no se usan. Usa un volumen nuevo
(`docker compose -p <nombre> up -d --build`) o recréalo con
`docker compose down -v`, que borra los datos locales.

## Build y tests

```bash
mvn clean verify
```

El build compila los nueve módulos y ejecuta las pruebas de los siete servicios,
incluidos sus escenarios Cucumber, con H2 en memoria, y las de rutas del gateway. El pipeline de GitHub Actions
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
| `IAM_SERVICE_URL` | URL interna de iam (concerts, communities, connections y relatedevents) |
| `CONCERTS_SERVICE_URL` | URL interna de concerts (relatedevents y gateway) |
| `NOTIFICATIONS_SERVICE_URL` | URL interna de notifications (concerts, communities y gateway) |
| `COMMUNITIES_SERVICE_URL`, `CONNECTIONS_SERVICE_URL`, `RELATEDEVENTS_SERVICE_URL` | URL internas de communities, connections y relatedevents (gateway) |
| `FIREBASE_CREDENTIALS_PATH` | Ruta del JSON de Firebase (notifications) |

## Estructura

```
common/                 kernel compartido y seguridad
iam-service/            servicio de identidad y usuarios
concerts-service/       servicio de conciertos
communities-service/    servicio de comunidades, foros y publicaciones
connections-service/    servicio de conexiones
relatedevents-service/  servicio de eventos relacionados
analytics-service/      servicio de analítica
notifications-service/  servicio de notificaciones
gateway/                gateway MVC
docker/postgres/        script de creación de bases
docs/adr/               decisiones de arquitectura
secrets/                cuenta de servicio de Firebase (no versionada)
```

Las decisiones de arquitectura están documentadas en
[`docs/adr/0001-sprint-1-microservices-extraction.md`](docs/adr/0001-sprint-1-microservices-extraction.md),
[`docs/adr/0002-iam-service-extraction.md`](docs/adr/0002-iam-service-extraction.md),
[`docs/adr/0003-concerts-service-extraction.md`](docs/adr/0003-concerts-service-extraction.md),
[`docs/adr/0004-communities-and-connections-extraction.md`](docs/adr/0004-communities-and-connections-extraction.md)
y [`docs/adr/0005-relatedevents-extraction-and-monolith-retirement.md`](docs/adr/0005-relatedevents-extraction-and-monolith-retirement.md).
