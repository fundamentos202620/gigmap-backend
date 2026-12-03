# ADR 0002: Extracción de iam-service

- Estado: Aceptado
- Fecha: 2026-12-02
- Contexto: Sprint 2 de la migración de GigMap

## Contexto

`authentication` es el contexto del que dependen todos los que quedan en el
monolito. `User` mantenía relaciones JPA con `Community`, `Post` y `Concert`, y
los demás contextos usaban `User` y `UserRepository` directamente, por lo que
existía un ciclo de dependencias.

## Decisión

1. **Servicio propio.** `iam-service` (puerto 8084, base `gigmap_iam`) atiende
   `/api/v1/auth`, `/api/v1/users` y `/api/v1/artists`. El contexto se elimina
   del monolito y `AnalyticsPort` pasa a iam.
2. **Referencias por id.** Las entidades del monolito guardan el id del usuario.
   Las relaciones de muchos a muchos pasan a colecciones de ids y conservan sus
   tablas: `community_members`, `user_likes`, `concert_attendees` y
   `related_event_participants`.
3. **Capa anticorrupción.** El puerto `UsersContextFacade` y su adaptador REST
   aíslan a los demás contextos. `UserReference` conserva la forma JSON de
   `UserResource`, así que el contrato público no cambia.
4. **Consulta por lote.** `GET /api/v1/users?ids=1,2` evita una llamada por
   elemento al componer listas.
5. **Fallos acotados.** Los clientes REST usan 2 s para conectar y 5 s para leer.
   Si iam no responde, las lecturas se sirven sin datos de usuario y los comandos
   responden 503.
6. **El JWT no cambia.** No incluye el rol: se consulta en iam cuando un caso de
   uso lo requiere, de modo que los tokens emitidos siguen siendo válidos.
7. **BDD ejecutable.** Los escenarios de registro e inicio de sesión se ejecutan
   con Cucumber. Las peticiones no válidas responden 400 en lugar de 500.

## Consecuencias

- El monolito depende de la disponibilidad de iam para los comandos que validan
  un usuario.
- No hay integridad referencial entre bases: borrar un usuario puede dejar ids
  huérfanos.
- Con iam caído, `artist` puede llegar nulo.
- Los volúmenes de base de datos anteriores conservan claves foráneas hacia
  `users`; deben recrearse o migrarse.
- Siguen pendientes la autenticación de los endpoints internos, la autorización
  por rol y los reintentos hacia notifications.

## Alternativas descartadas

- **Réplica local de usuarios por eventos**: requiere un broker y consistencia
  eventual que el alcance actual no justifica.
- **Rol como claim del JWT**: un cambio de rol no tendría efecto hasta que
  expire el token.
- **Base compartida**: mantiene el acoplamiento que se busca eliminar.
