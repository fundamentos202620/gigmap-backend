Feature: Publicar en una comunidad
  Como fan de la música
  Quiero publicar y reaccionar en una comunidad
  Para compartir contenido con otros usuarios

  Background:
    Given existe un usuario registrado en el sistema
    And existe una comunidad llamada "Rock Fans Perú"

  Scenario: Publicar en una comunidad
    When el usuario publica "Hola a todos" en la comunidad
    Then el sistema debe responder con el código 201
    And se debe solicitar el aviso de la publicación con su id

  Scenario: Publicar cuando las notificaciones no están disponibles
    Given el servicio de notificaciones no está disponible
    When el usuario publica "Hola a todos" en la comunidad
    Then el sistema debe responder con el código 201
    And la publicación debe quedar guardada

  Scenario: Publicar sin el servicio de usuarios
    Given el servicio de usuarios no está disponible
    When el usuario publica "Hola a todos" en la comunidad
    Then el sistema debe responder con el código 503

  Scenario: Dar like a la publicación de otro usuario
    Given otro usuario publicó en la comunidad
    When el usuario da like a la publicación
    Then el sistema debe responder con el código 200
    And la publicación debe incluir el like del usuario
    And se debe solicitar el aviso al autor

  Scenario: Dar like dos veces a una publicación
    Given otro usuario publicó en la comunidad
    And el usuario da like a la publicación
    When el usuario da like a la publicación
    Then el sistema debe responder con el código 400

  Scenario: Consultar sin autenticación
    When un visitante sin token consulta las comunidades
    Then el sistema debe responder con el código 403
