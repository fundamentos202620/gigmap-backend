Feature: Eventos asociados a un concierto
  Como usuario
  Quiero crear, consultar y asistir a eventos asociados a un concierto
  Para conocer a otros fans

  Background:
    Given un usuario autenticado y un concierto publicado

  @US34
  Scenario: Crear un evento asociado
    When crea el evento "Previa en el parque" para el concierto
    Then el sistema debe responder con el código 201
    And el evento "Previa en el parque" debe aparecer en el concierto con fecha y lugar

  @US34
  Scenario: Crear un evento para un concierto inexistente
    When crea el evento "Previa" para un concierto inexistente
    Then el sistema debe responder con el código 400

  @US34
  Scenario: Crear un evento con una fecha pasada
    When crea el evento "Previa" con una fecha pasada
    Then el sistema debe responder con el código 400

  @US34
  Scenario: Crear un evento sin el servicio de conciertos
    Given el servicio de conciertos no está disponible
    When crea el evento "Previa" para el concierto
    Then el sistema debe responder con el código 503

  @US34
  Scenario: Cambiar el estado de un evento ya iniciado
    Given el concierto tiene el evento ya iniciado "Previa"
    When cambia su estado a "ENCURSO" sin repetir el id en el cuerpo
    Then el sistema debe responder con el código 200
    And el estado del evento debe ser "ENCURSO"

  @US34
  Scenario: Eliminar un evento
    Given el concierto tiene el evento "Previa"
    When elimina el evento
    Then el sistema debe responder con el código 200
    When consulta los eventos del concierto
    Then el sistema debe responder con el código 404

  @US24
  Scenario: Ver los eventos de un concierto
    Given el concierto tiene el evento "Previa en el parque"
    When consulta los eventos del concierto
    Then el sistema debe responder con el código 200
    And la lista debe contener "Previa en el parque" con fecha y lugar

  @US24
  Scenario: Ver todos los eventos relacionados
    Given el concierto tiene el evento "Previa en el parque"
    When consulta todos los eventos relacionados
    Then el sistema debe responder con el código 200
    And la lista debe contener "Previa en el parque" con fecha y lugar

  @US24
  Scenario: Concierto sin eventos
    When consulta los eventos del concierto
    Then el sistema debe responder con el código 404

  @US24
  Scenario: Consultar sin autenticación
    When un visitante sin token consulta los eventos
    Then el sistema debe responder con el código 403

  @US30
  Scenario: Ver el detalle de un evento
    Given el concierto tiene el evento "Previa en el parque"
    When consulta el detalle del evento
    Then el sistema debe responder con el código 200
    And el detalle debe mostrar la ubicación, la fecha y la descripción

  @US25
  Scenario: Confirmar asistencia
    Given el concierto tiene el evento "Previa"
    When confirma su asistencia
    Then el sistema debe responder con el código 200
    And el usuario debe figurar como participante

  @US25
  Scenario: Confirmar asistencia a un evento ya iniciado
    Given el concierto tiene el evento ya iniciado "Previa"
    When confirma su asistencia
    Then el sistema debe responder con el código 200
    And el usuario debe figurar como participante

  @US25
  Scenario: Cancelar asistencia
    Given el concierto tiene el evento "Previa"
    And el usuario confirmó su asistencia
    When cancela su asistencia
    Then el sistema debe responder con el código 200
    And el evento no debe tener participantes

  @US25
  Scenario: Confirmar asistencia a un evento inexistente
    When confirma su asistencia a un evento inexistente
    Then el sistema debe responder con el código 404

  @US25
  Scenario: Confirmar asistencia sin el servicio de usuarios
    Given el concierto tiene el evento "Previa"
    And el servicio de usuarios no está disponible
    When confirma su asistencia
    Then el sistema debe responder con el código 503
