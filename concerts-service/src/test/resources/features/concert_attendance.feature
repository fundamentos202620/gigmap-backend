Feature: Confirmar asistencia a un concierto
  Como fan
  Quiero confirmar o cancelar mi asistencia a un concierto
  Para organizar los eventos a los que iré

  Background:
    Given existe un concierto publicado
    And existe un usuario con rol "FAN"

  Scenario: Confirmar asistencia
    When el usuario confirma su asistencia al concierto
    Then el sistema debe responder con el código 200
    And el usuario debe figurar entre los asistentes

  Scenario: Cancelar asistencia
    Given el usuario confirma su asistencia al concierto
    When el usuario cancela su asistencia al concierto
    Then el sistema debe responder con el código 200
    And el usuario no debe figurar entre los asistentes

  Scenario: Confirmar asistencia con un usuario inexistente
    When un usuario inexistente confirma su asistencia al concierto
    Then el sistema debe responder con el código 400

  Scenario: Confirmar asistencia sin el servicio de usuarios
    Given el servicio de usuarios no está disponible
    When el usuario confirma su asistencia al concierto
    Then el sistema debe responder con el código 503

  Scenario: Consultar el concierto sin el servicio de usuarios
    Given el servicio de usuarios no está disponible
    When el usuario consulta el concierto
    Then el sistema debe responder con el código 200
    And el concierto no debe incluir los datos del artista

  Scenario: Consultar sin autenticación
    When un visitante sin token consulta el concierto
    Then el sistema debe responder con el código 403
