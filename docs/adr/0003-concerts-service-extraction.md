# ADR 0003: Extracción de concerts-service

- Estado: Aceptado
- Fecha: 2026-12-02
- Contexto: Sprint 2 de la migración de GigMap

## Contexto

`relatedevents` usaba directamente las entidades y los repositorios de
`concerts` (`Concert`, `Venue` y `ConcertStatus`). Además, el planificador de
recordatorios se ejecutaba cada minuto sobre una ventana de una hora, por lo que
podía repetir el mismo recordatorio.

## Decisión

1. **Servicio propio.** `concerts-service` (puerto 8085, base `gigmap_concerts`)
   atiende `/api/v1/concerts` y contiene el planificador.
2. **ACL por consumidor.** El servicio define sus propios puertos hacia iam y
   notifications en `application/internal/outboundservices/acl`. No se comparten
   mediante `common` para que cada consumidor evolucione por separado.
3. **Eventos relacionados independientes.** `RelatedEvent` guarda `concertId` y
   tiene su propio `Venue` y `EventStatus`, con la misma forma JSON. La
   existencia del concierto se comprueba con `ConcertsContextFacade`.
4. **Recordatorios.** Se ejecutan cada hora sobre ventanas consecutivas
   `[inicio, fin)` alineadas con la hora. Un envío fallido se registra y no
   impide los demás.
5. **BDD.** Los escenarios de creación y asistencia se ejecutan con Cucumber.

## Consecuencias

- Crear un evento relacionado requiere que concerts e iam estén disponibles; si
  no, responde 503.
- Los datos de los lugares quedan duplicados entre ambos contextos y pueden
  divergir.
- Al eliminar un concierto pueden quedar eventos relacionados huérfanos: la
  clave foránea que lo impedía ya no existe.
- Un recordatorio fallido no se reintenta, y los de una hora en la que el
  servicio estuvo detenido no se envían. Con varias instancias se repetirían.
- Se usa la hora local del contenedor (UTC por defecto), igual que antes.

## Alternativas descartadas

- **Entidad `Venue` en `common`**: comparte modelo de dominio entre servicios.
- **Registrar los envíos en una tabla**: evita duplicados y permite reintentos,
  pero se difiere hasta introducir mensajería.
