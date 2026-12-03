# ADR 0004: Extracción de communities-service y connections-service

- Estado: Aceptado
- Fecha: 2026-12-02
- Contexto: Sprint 3 de la migración de GigMap

## Contexto

Quedan en el monolito `communities`, `connections` y `relatedevents`. Ningún
contexto importa `communities` ni `connections`. Además:

- un fallo de notifications hace fallar la creación de publicaciones y los likes,
  y el aviso de publicación nueva se envía sin su id;
- `GET /connections/requests/outgoing` devuelve las solicitudes recibidas;
- la app no envía `requesterId` ni `userId` en las solicitudes de conexión, y en
  los reportes envía `userId` y solo indica el hilo o comentario en la ruta;
- varios errores del cliente responden 500.

## Decisión

1. **`communities-service`** (puerto 8086, base `gigmap_communities`) atiende
   `/api/v1/communities`, `/api/v1/forums` y `/api/v1/posts`, que comparten el
   agregado `Community`.
2. **`connections-service`** (puerto 8087, base `gigmap_connections`) atiende
   `/api/v1/connections`.
3. **ACL por consumidor**, como en el ADR 0003. El puerto hacia notifications se
   retira del monolito.
4. **Notificaciones tolerantes.** Los eventos se atienden después de confirmar la
   transacción; un fallo se registra y no afecta a la operación.
5. **Compatibilidad con la app.** `requesterId` y `userId` son opcionales en
   connections y por defecto son el usuario autenticado. En foros, los ids de la
   ruta prevalecen sobre los del cuerpo, y `reporterId` admite el alias `userId`.
6. **CQRS en connections.** `ConnectionService` se divide en un servicio de
   comandos y otro de consultas.
7. **Errores.** Los parámetros ausentes o inválidos responden 400 desde `common`.
   Las referencias inexistentes responden 400, como en concerts, y los recursos
   consultados que no existen, 404.

## Consecuencias

- El monolito solo conserva `relatedevents`.
- Publicar, dar like, unirse a una comunidad y solicitar una conexión requieren
  iam; si no está disponible, responden 503.
- Un aviso fallido no se reintenta, y la llamada síncrona puede demorar la
  respuesta hasta el límite de lectura (5 s).
- Al eliminar una comunidad se eliminan sus publicaciones, hilos, comentarios y
  reacciones; los reportes se conservan.
- Solo el destinatario puede aceptar una solicitud. Los demás ids recibidos no se
  contrastan con el token: la autorización por propietario sigue pendiente.
- Las bases nuevas arrancan vacías; no se migran datos.

## Alternativas descartadas

- **Separar foros y publicaciones de comunidades**: introduce transacciones
  distribuidas sin una necesidad de escalado.
- **Unir connections a iam**: mezcla identidad con relaciones sociales.
- **Broker de mensajería**: permitiría reintentos, pero se difiere por su costo
  operativo.
