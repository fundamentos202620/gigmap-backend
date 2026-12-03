package com.staybits.gigmapapi.analytics.interfaces.rest;

import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.queries.CountAnalyticsEventsQuery;
import com.staybits.gigmapapi.analytics.domain.model.queries.GetExternalLinkClicksQuery;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import com.staybits.gigmapapi.analytics.domain.services.AnalyticsEventCommandService;
import com.staybits.gigmapapi.analytics.domain.services.AnalyticsEventQueryService;
import com.staybits.gigmapapi.analytics.interfaces.rest.resources.AnalyticsEventResource;
import com.staybits.gigmapapi.analytics.interfaces.rest.resources.CreateAnalyticsEventResource;
import com.staybits.gigmapapi.analytics.interfaces.rest.transform.AnalyticsEventResourceFromEntityAssembler;
import com.staybits.gigmapapi.analytics.interfaces.rest.transform.CreateAnalyticsEventCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/v1/analytics", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Analytics", description = "Analytics event tracking endpoints")
public class AnalyticsController {

    private final AnalyticsEventCommandService analyticsEventCommandService;
    private final AnalyticsEventQueryService analyticsEventQueryService;

    public AnalyticsController(AnalyticsEventCommandService analyticsEventCommandService,
                               AnalyticsEventQueryService analyticsEventQueryService) {
        this.analyticsEventCommandService = analyticsEventCommandService;
        this.analyticsEventQueryService = analyticsEventQueryService;
    }

    @PostMapping("/events")
    @Operation(summary = "Register analytics event", description = "Register a new analytics event for experimental KPIs")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Event registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid event type or request body")
    })
    public ResponseEntity<AnalyticsEventResource> createEvent(@RequestBody CreateAnalyticsEventResource resource) {
        var command = CreateAnalyticsEventCommandFromResourceAssembler.toCommandFromResource(resource);
        var event = analyticsEventCommandService.handle(command);
        return new ResponseEntity<>(AnalyticsEventResourceFromEntityAssembler.toResourceFromEntity(event), HttpStatus.CREATED);
    }

    @GetMapping("/count")
    @Operation(summary = "Count events", description = "Count events for a user and type in a time window")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Number of events"),
        @ApiResponse(responseCode = "400", description = "Missing or invalid parameter")
    })
    public ResponseEntity<Long> countEvents(
            @Parameter(example = "1") @RequestParam Long userId,
            @Parameter(example = "ARTIST_FOLLOWED") @RequestParam String eventType,
            @Parameter(example = "2026-12-01T00:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @Parameter(example = "2026-12-31T23:59:59") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        var type = AnalyticsEventType.valueOf(eventType.toUpperCase());
        return ResponseEntity.ok(analyticsEventQueryService.handle(new CountAnalyticsEventsQuery(userId, type, start, end)));
    }

    @GetMapping("/external-link-clicks")
    @Operation(summary = "List external link clicks", description = "Return metadata of external link clicks in a time window")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Metadata of each click; empty if there are none"),
        @ApiResponse(responseCode = "400", description = "Missing or invalid parameter")
    })
    public ResponseEntity<List<String>> externalLinkClicks(
            @Parameter(example = "1") @RequestParam Long userId,
            @Parameter(example = "2026-12-01T00:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @Parameter(example = "2026-12-31T23:59:59") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        var events = analyticsEventQueryService.handle(new GetExternalLinkClicksQuery(userId, start, end));
        return ResponseEntity.ok(events.stream().map(AnalyticsEvent::getMetadata).toList());
    }
}
