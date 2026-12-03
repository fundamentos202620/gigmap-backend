package com.staybits.gigmapapi.relatedevents.interfaces.rest.resources;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateRelatedEventResource(
        @Schema(example = "1", description = "Optional and ignored: the id of the path prevails") Long id,
        @Schema(example = "Previa en el parque") String titulo,
        @Schema(example = "2027-01-15T18:00:00") LocalDateTime datehour,
        @Schema(example = "Juntada de fans antes del concierto") String descripcion,
        VenueResource venue,
        @Schema(example = "ENCURSO", allowableValues = {"BORRADOR", "PUBLICADO", "ENCURSO", "FINALIZADO", "CANCELADO"}) String status
) {
    public UpdateRelatedEventResource {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("titulo cannot be null or blank");
        }
        if (titulo.length() > 200) {
            throw new IllegalArgumentException("titulo cannot exceed 200 characters");
        }
        if (datehour == null) {
            throw new IllegalArgumentException("datehour cannot be null");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("descripcion cannot be null or blank");
        }
        if (venue == null || venue.name() == null || venue.name().isBlank() || venue.address() == null || venue.address().isBlank()) {
            throw new IllegalArgumentException("venue cannot be null and must have name and address");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status cannot be null or blank");
        }
    }
}
