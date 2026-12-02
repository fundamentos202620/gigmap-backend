Feature: Registrar y consultar eventos de analítica
  Como equipo de GigMap
  Quiero registrar las interacciones de los usuarios
  Para calcular las métricas del producto

  Scenario: Registrar un evento
    When se registra el evento "ARTIST_FOLLOWED" con el detalle "artistId=2"
    Then el sistema debe responder con el código 201
    And el evento registrado debe ser "ARTIST_FOLLOWED"

  Scenario: Registrar un tipo en minúsculas
    When se registra el evento "map_viewed" con el detalle "lima"
    Then el sistema debe responder con el código 201
    And el evento registrado debe ser "MAP_VIEWED"

  Scenario: Registrar un tipo inexistente
    When se registra el evento "UNKNOWN" con el detalle "x"
    Then el sistema debe responder con el código 400

  Scenario: Registrar un evento sin usuario
    When se registra un evento sin usuario
    Then el sistema debe responder con el código 400

  Scenario: Contar eventos por tipo
    Given se registró el evento "ARTIST_FOLLOWED" con el detalle "artistId=2"
    And se registró el evento "ARTIST_FOLLOWED" con el detalle "artistId=3"
    And se registró el evento "MAP_VIEWED" con el detalle "lima"
    When se cuentan los eventos "ARTIST_FOLLOWED" del último día
    Then el total debe ser 2

  Scenario: Contar fuera del periodo
    Given se registró el evento "MAP_VIEWED" con el detalle "lima"
    When se cuentan los eventos "MAP_VIEWED" de la semana anterior
    Then el total debe ser 0

  Scenario: Contar sin indicar el periodo
    When se cuentan los eventos "MAP_VIEWED" sin indicar el periodo
    Then el sistema debe responder con el código 400

  Scenario: Consultar los enlaces externos visitados
    Given se registró el evento "EXTERNAL_LINK_CLICKED" con el detalle "spotify"
    And se registró el evento "MAP_VIEWED" con el detalle "lima"
    When se consultan los enlaces externos visitados
    Then el sistema debe responder con el código 200
    And la lista debe contener solo "spotify"

  Scenario: Registrar sin autenticación
    When un visitante sin token registra un evento
    Then el sistema debe responder con el código 403
