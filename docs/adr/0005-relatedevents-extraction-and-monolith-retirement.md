# ADR 0005: Extracción de relatedevents-service y retiro del monolito

- Estado: Aceptado
- Fecha: 2026-12-02
- Contexto: Sprint 4 de la migración de GigMap

## Contexto

`relatedevents` es el único contexto del monolito. Además:

- la app consulta `GET /api/v1/related-events`, que no existe;
- la actualización usa el id del cuerpo e ignora el de la ruta;
- la participación en un evento inexistente responde 400, aunque documenta 404;
- la fecha futura se valida en la entidad, también al registrar participantes;
- la ruta general del gateway llega al monolito, incluida `/api/v1/internal/**`;
- analytics no tiene pruebas ni capa de aplicación, y notifications no tiene
  escenarios de comportamiento.

## Decisión

1. **`relatedevents-service`** (puerto 8088, base `gigmap_relatedevents`) atiende
   `/api/v1/related-events`. Los recintos son propios del servicio.
2. **ACL por consumidor** hacia iam y concerts, como en los ADR 0003 y 0004.
3. **Retiro del monolito.** Se eliminan el módulo, el contenedor, la base y la ruta
   general. El gateway solo publica rutas declaradas; el resto responde 404.
4. **Compatibilidad con la app.** Se agrega el listado general. El id de la ruta
   prevalece en la actualización y el del cuerpo es opcional.
5. **Reglas.** La fecha se valida al crear y al cambiarla. Participar en un evento
   inexistente responde 404; un usuario inexistente, 400.
6. **Analytics** separa comandos y consultas, sin cambiar su contrato.
7. **Pruebas.** Cada microservicio tiene pruebas unitarias y escenarios Cucumber;
   el gateway prueba el destino de cada ruta.

## Consecuencias

- Crear un evento requiere iam y concerts, y sumar un participante requiere iam; si
  no están disponibles, responden 503. Las consultas no dependen de otros servicios.
- Al eliminar un concierto, sus eventos relacionados se conservan.
- El recinto se busca por nombre y conserva los datos del primer registro.
- `/api/v1/internal/**` no se alcanza por el gateway, pero el compose local publica
  los puertos de los servicios para abrir Swagger. Fuera del entorno local no deben
  publicarse.
- Sigue pendiente la autorización por propietario y por rol del organizador.
- Las bases nuevas arrancan vacías; no se migran datos.

## Alternativas descartadas

- **Unir relatedevents a concerts**: mezcla agregados con propietarios distintos.
- **Mantener el monolito como respaldo**: duplica la operación y oculta rutas sin
  asignar.
- **Eliminar eventos al eliminar el concierto**: crea una dependencia circular entre
  concerts y relatedevents; se reconsidera con mensajería.
