Feature: Participar en un foro
  Como fan de la música
  Quiero participar en los hilos de un foro
  Para conversar con otros usuarios

  Background:
    Given existe un usuario registrado en el sistema
    And existe una comunidad llamada "Rock Fans Perú"
    And existe un hilo en el foro

  Scenario: Comentar un hilo
    When el usuario comenta "Buen tema" en el hilo
    Then el sistema debe responder con el código 201
    And el detalle del hilo debe incluir el comentario "Buen tema"

  Scenario: Ver un hilo sin el servicio de usuarios
    Given el usuario comenta "Buen tema" en el hilo
    And el servicio de usuarios no está disponible
    When el usuario consulta el hilo
    Then el sistema debe responder con el código 200
    And el comentario no debe incluir el nombre del autor

  Scenario: Reaccionar a un hilo
    When el usuario reacciona al hilo con "LIKE"
    Then el sistema debe responder con el código 201

  Scenario: Reaccionar con un emoji desconocido
    When el usuario reacciona al hilo con "PIZZA"
    Then el sistema debe responder con el código 400

  Scenario: Reportar un hilo desde la aplicación
    When el usuario reporta el hilo por "Spam"
    Then el sistema debe responder con el código 201
    And el reporte debe identificar el hilo y al usuario
