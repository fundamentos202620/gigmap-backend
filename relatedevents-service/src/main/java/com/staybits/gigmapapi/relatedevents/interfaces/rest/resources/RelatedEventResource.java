package com.staybits.gigmapapi.relatedevents.interfaces.rest.resources;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record RelatedEventResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long concertId,
        @Schema(example = "Previa en el parque") String titulo,
        @Schema(example = "2027-01-15T18:00:00") LocalDateTime datehour,
        @Schema(example = "Juntada de fans antes del concierto") String descripcion,
        @Schema(example = "PREVIA", allowableValues = {"PREVIA", "AFTERPARTY"}) String tipo,
        VenueResource venue,
        @Schema(example = "PUBLICADO", allowableValues = {"BORRADOR", "PUBLICADO", "ENCURSO", "FINALIZADO", "CANCELADO"}) String status,
        @Schema(example = "2") Long organizadorId,
        @Schema(example = "[3]") List<Long> participantes) {
}
