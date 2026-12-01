# ADR 0001: Extracción por etapas hacia microservicios en un monorepo

- Estado: Aceptado
- Fecha: 2026-11-26
- Contexto: Sprint 1 de la migración de GigMap

## Contexto

El backend de GigMap era una aplicación Spring Boot única con siete contextos
delimitados (analytics, notifications, authentication, concerts, communities,
connections y relatedevents) compartiendo un solo proceso y una sola base de
datos. El objetivo es migrar a microservicios sin reescribir el producto ni
romper los clientes existentes.

Dos contextos son hojas en el grafo de dependencias: `analytics` y
`notifications`. Ningún otro contexto depende de ellos, y ellos no dependen de
ningún contexto de negocio. Eso los vuelve candidatos naturales para una
primera extracción de bajo riesgo.

## Decisión

### 1. Monorepo Maven multi-módulo

Se adopta un repositorio único con un pom padre agregador y los módulos:

| Módulo | Rol |
|---|---|
| `common` | Kernel compartido y seguridad JWT |
| `monolith` | Contextos aún no extraídos |
| `analytics-service` | Captura y consulta de eventos |
| `notifications-service` | Tokens de dispositivo y push |
| `gateway` | Punto de entrada de clientes externos |

El monorepo mantiene una sola historia, un solo pipeline y una sola versión de
dependencias durante la migración. La extracción a repositorios separados queda
para cuando cada servicio tenga un ciclo de vida independiente.

### 2. Extracción real, no simulada

`analytics` y `notifications` se mudan a módulos con su propia aplicación
Spring Boot, su propio `Dockerfile` y su propia base de datos. No quedan como
paquetes dentro del monolito. Cada servicio usa `scanBasePackages =
"com.staybits.gigmapapi"` para recoger la configuración del kernel compartido.

### 3. Comunicación síncrona por REST directo

Las llamadas servicio a servicio van directas a la URL del servicio, sin pasar
por el gateway. El gateway solo atiende a clientes externos. En el monolito se
conservan los puertos de dominio (`NotificationsContextFacade`, `AnalyticsPort`)
y se añaden adaptadores REST en `infrastructure/rest`. Los adaptadores actúan
como capa anticorrupción: los DTOs son privados del adaptador y los errores se
traducen en la frontera.

Se difiere un broker de mensajes (RabbitMQ) a los Sprints 2 y 3, cuando los
eventos asíncronos justifiquen su coste operativo. Para el Sprint 1, las
consultas de estadísticas y los recordatorios necesitan respuesta inmediata o
son disparos puntuales, y REST cubre el caso sin infraestructura extra.

### 4. Seguridad compartida, validación por servicio

El `JwtService` y el `JwtAuthenticationFilter` viven en `common`. Cada servicio
valida el JWT por sí mismo y el gateway reenvía la cabecera `Authorization`.
Así, un servicio sigue protegido aunque se alcance sin pasar por el gateway.

### 5. Una base de datos por servicio

Cada servicio tiene su propia base en un único contenedor PostgreSQL local. El
esquema se gestiona con JPA `ddl-auto=update`, igual que en el monolito. Se
descarta Flyway en este sprint para no añadir migraciones a mantener mientras
el esquema todavía se está estabilizando.

### 6. Configuración por entorno

Ninguna credencial vive en `application.properties`. Docker Compose lee un
archivo `.env` y cada servicio recibe variables de entorno. Las credenciales de
Firebase se montan como archivo JSON en el contenedor de notifications. Esto
también elimina las credenciales de Supabase que estaban en texto plano.

## Consecuencias

### Positivas

- `analytics` y `notifications` despliegan y escalan de forma independiente.
- El monolito reduce su superficie y su base de datos deja de crecer con tablas
  de notificaciones y eventos.
- El pipeline compila y prueba todos los módulos en un solo comando.
- La extracción es reversible: los puertos del monolito permiten volver a una
  implementación local sin tocar los casos de uso.

### Negativas y riesgos asumidos

- Hay paquetes divididos entre `common`, los servicios y el monolito. Es válido
  en el classpath, pero exige disciplina para no duplicar lógica.
- `AnalyticsEventType` existe en el servicio y en el monolito. El monolito solo
  lo usa como contrato del puerto; si crece, conviene publicarlo como librería.
- Los endpoints internos de notifications (`/api/v1/internal/**`) no validan
  JWT porque el planificador de recordatorios no tiene contexto de usuario. En
  local quedan aislados por la red de Compose. Antes de producción deben
  protegerse con una clave de servicio o mTLS.
- No hay transacciones distribuidas. Si el servicio de notifications no está
  disponible, el monolito propaga el error. Se aceptará y resolverá con
  reintentos o eventos en el Sprint 2.
- `ddl-auto=update` no versiona el esquema. Es una deuda consciente para este
  sprint.

## Alternativas descartadas

- **Microservicios desde cero por contexto en el Sprint 1**: demasiado alcance
  y riesgo para un solo sprint.
- **Gateway reactivo (WebFlux)**: el resto del stack es Spring MVC; Gateway MVC
  evita mezclar modelos de programación.
- **Broker desde el inicio**: infraestructura y contratos de eventos que todavía
  no se necesitan.
- **Credenciales en propiedades**: incompatible con entornos efímeros y con la
  higiene de secretos.
