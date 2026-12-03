Feature: Conectar con otros fans
  Como fan
  Quiero enviar y responder solicitudes de conexión
  Para interactuar con otros fans

  Background:
    Given existen los fans "Ana" y "Luis"

  Scenario: Enviar una solicitud desde la aplicación
    When "Ana" solicita conectar con "Luis"
    Then el sistema debe responder con el código 201
    And "Ana" debe tener una solicitud enviada a "Luis"
    And "Luis" debe tener una solicitud recibida de "Ana"
    And "Luis" no debe tener solicitudes enviadas

  Scenario: Aceptar una solicitud
    Given "Ana" solicita conectar con "Luis"
    When "Luis" acepta la solicitud
    Then el sistema debe responder con el código 200
    And "Ana" y "Luis" deben estar conectados

  Scenario: Aceptar una solicitud propia
    Given "Ana" solicita conectar con "Luis"
    When "Ana" acepta la solicitud
    Then el sistema debe responder con el código 400
    And "Ana" y "Luis" no deben estar conectados

  Scenario: Rechazar una solicitud
    Given "Ana" solicita conectar con "Luis"
    When "Luis" rechaza la solicitud
    Then el sistema debe responder con el código 200
    And "Ana" y "Luis" no deben estar conectados

  Scenario: Aceptar una solicitud ya rechazada
    Given "Ana" solicita conectar con "Luis"
    And "Luis" rechaza la solicitud
    When "Luis" acepta la solicitud
    Then el sistema debe responder con el código 400

  Scenario: Repetir una solicitud pendiente
    Given "Ana" solicita conectar con "Luis"
    When "Ana" solicita conectar con "Luis"
    Then el sistema debe responder con el código 400

  Scenario: Enviar una solicitud sin el servicio de usuarios
    Given el servicio de usuarios no está disponible
    When "Ana" solicita conectar con "Luis"
    Then el sistema debe responder con el código 503

  Scenario: Ver conexiones sin el servicio de usuarios
    Given "Ana" solicita conectar con "Luis"
    And "Luis" acepta la solicitud
    And el servicio de usuarios no está disponible
    When "Ana" consulta sus conexiones
    Then el sistema debe responder con el código 200
    And la conexión no debe incluir el nombre del usuario

  Scenario: Consultar sin indicar el usuario
    When "Ana" consulta las solicitudes recibidas sin indicar el usuario
    Then el sistema debe responder con el código 400

  Scenario: Consultar sin autenticación
    When un visitante sin token consulta las conexiones
    Then el sistema debe responder con el código 403
