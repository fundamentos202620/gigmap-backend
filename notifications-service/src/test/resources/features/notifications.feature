Feature: Recibir notificaciones
  Como usuario
  Quiero recibir avisos de mis interacciones y conciertos
  Para mantenerme al tanto de la actividad

  Background:
    Given "Ana" registró el dispositivo "ana-phone"
    And "Luis" registró el dispositivo "luis-phone"

  @US29
  Scenario: Recibir un aviso por un like
    When "Luis" da like a una publicación de "Ana"
    Then "Ana" debe tener 1 notificación con el título "Nueva interacción"
    And el dispositivo "ana-phone" debe recibir 1 aviso
    And "Luis" no debe tener notificaciones

  @US29
  Scenario: Avisar una publicación nueva a los demás usuarios
    When "Ana" publica "Hola" en la comunidad "Rock Fans"
    Then "Luis" debe tener 1 notificación con el título "Ana en Rock Fans"
    And "Ana" no debe tener notificaciones

  Scenario: Recibir el recordatorio de un concierto
    When se envía a "Ana" el recordatorio del concierto "Rock Night"
    Then "Ana" debe tener 1 notificación con el título "Recordatorio de Concierto: Rock Night"
    And el dispositivo "ana-phone" debe recibir 1 aviso

  Scenario: No repetir el recordatorio
    When se envía a "Ana" el recordatorio del concierto "Rock Night"
    And se envía a "Ana" el recordatorio del concierto "Rock Night"
    Then "Ana" debe tener 1 notificación con el título "Recordatorio de Concierto: Rock Night"

  Scenario: Registrar un dispositivo ya registrado
    When "Ana" registra el dispositivo "ana-phone"
    Then el sistema debe responder con el código 400

  Scenario: Registrar un dispositivo sin usuario
    When se registra un dispositivo sin usuario
    Then el sistema debe responder con el código 400

  Scenario: Enviar una notificación a un dispositivo
    When se envía una notificación al dispositivo "ana-phone"
    Then el sistema debe responder con el código 201
    And el dispositivo "ana-phone" debe recibir 1 aviso

  Scenario: Consultar sin autenticación
    When un visitante sin token consulta las notificaciones
    Then el sistema debe responder con el código 403
