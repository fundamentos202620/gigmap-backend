package com.staybits.gigmapapi.relatedevents.interfaces.rest.resources;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateRelatedEventResource(
        @Schema(example = "1") Long concertId,
        @Schema(example = "Previa en el parque") String titulo,
        @Schema(example = "2027-01-15T18:00:00") LocalDateTime datehour,
        @Schema(example = "Juntada de fans antes del concierto") String descripcion,
        @Schema(example = "PREVIA", allowableValues = {"PREVIA", "AFTERPARTY"}) String tipo,
        VenueResource venue,
        @Schema(example = "PUBLICADO", allowableValues = {"BORRADOR", "PUBLICADO", "ENCURSO", "FINALIZADO", "CANCELADO"}) String status,
        @Schema(example = "2") Long organizadorId
) {
    public CreateRelatedEventResource {
        if (concertId == null || concertId <= 0) {
            throw new IllegalArgumentException("concertId must be greater than 0");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("titulo cannot be null or blank");
        }
        if (titulo.length() > 200) {
            throw new IllegalArgumentException("titulo cannot exceed 200 characters");
        }
        if (datehour == null) {
            throw new IllegalArgumentException("datehour cannot be null");
        }
        if (datehour.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("datehour cannot be in the past");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("descripcion cannot be null or blank");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("tipo cannot be null or blank");
        }
        if (venue == null || venue.name() == null || venue.name().isBlank() || venue.address() == null || venue.address().isBlank()) {
            throw new IllegalArgumentException("venue cannot be null and must have name and address");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status cannot be null or blank");
        }
        if (organizadorId == null || organizadorId <= 0) {
            throw new IllegalArgumentException("organizadorId must be greater than 0");
        }
    }
}
