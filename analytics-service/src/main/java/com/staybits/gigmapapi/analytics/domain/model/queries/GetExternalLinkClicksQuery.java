package com.staybits.gigmapapi.analytics.domain.model.queries;

import java.time.LocalDateTime;

public record GetExternalLinkClicksQuery(Long userId, LocalDateTime start, LocalDateTime end) {
}
