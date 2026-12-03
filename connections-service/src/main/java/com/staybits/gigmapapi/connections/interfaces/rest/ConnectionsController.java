package com.staybits.gigmapapi.connections.interfaces.rest;

import org.springframework.security.core.context.SecurityContextHolder;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.connections.domain.model.commands.AcceptConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.RejectConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.services.ConnectionCommandService;
import com.staybits.gigmapapi.connections.domain.services.ConnectionQueryService;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.ConnectionRequestResource;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.ConnectionResource;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.CreateConnectionRequestResource;
import com.staybits.gigmapapi.connections.interfaces.rest.transform.ConnectionRequestResourceFromEntityAssembler;
import com.staybits.gigmapapi.connections.interfaces.rest.transform.ConnectionResourceFromEntityAssembler;
import com.staybits.gigmapapi.connections.interfaces.rest.transform.CreateConnectionRequestCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/v1/connections", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Connections", description = "Operations related to Connections")
public class ConnectionsController {

    private final ConnectionCommandService connectionCommandService;
    private final ConnectionQueryService connectionQueryService;
    private final UsersContextFacade usersContextFacade;

    public ConnectionsController(ConnectionCommandService connectionCommandService,
            ConnectionQueryService connectionQueryService,
            UsersContextFacade usersContextFacade) {
        this.connectionCommandService = connectionCommandService;
        this.connectionQueryService = connectionQueryService;
        this.usersContextFacade = usersContextFacade;
    }

    @PostMapping("/requests")
    @Operation(summary = "Create a connection request", description = "Creates a new connection request to a target user. The requester is the authenticated user if requesterId is omitted.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Connection request created successfully"),
            @ApiResponse(responseCode = "400", description = "Target not found, already connected, or pending request"),
            @ApiResponse(responseCode = "503", description = "IAM service unavailable")
    })
    public ResponseEntity<ConnectionRequestResource> createRequest(@Parameter(description = "Requester id", example = "1") @RequestParam(required = false) Long requesterId,
            @RequestBody CreateConnectionRequestResource resource) {
        var command = CreateConnectionRequestCommandFromResourceAssembler.toCommandFromResource(actingUserId(requesterId), resource);
        var request = connectionCommandService.createRequest(command);

        if (request == null || request.getId() == null || request.getId() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        var response = ConnectionRequestResourceFromEntityAssembler.toResourceFromEntity(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/requests/incoming")
    @Operation(summary = "Get incoming connection requests", description = "Retrieve all pending connection requests for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requests found"),
            @ApiResponse(responseCode = "404", description = "No requests found")
    })
    public ResponseEntity<List<ConnectionRequestResource>> getIncomingRequests(@Parameter(description = "User id", example = "2") @RequestParam Long userId) {
        var requests = connectionQueryService.getPendingRequestsForUser(userId);

        if (requests.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var resources = ConnectionRequestResourceFromEntityAssembler.toResourcesFromEntities(requests);
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/requests/outgoing")
    @Operation(summary = "Get outgoing connection requests", description = "Retrieve all pending connection requests sent by a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requests found"),
            @ApiResponse(responseCode = "404", description = "No requests found")
    })
    public ResponseEntity<List<ConnectionRequestResource>> getOutgoingRequests(@Parameter(description = "User id", example = "2") @RequestParam Long userId) {
        var requests = connectionQueryService.getPendingRequestsFromUser(userId);

        if (requests.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var resources = ConnectionRequestResourceFromEntityAssembler.toResourcesFromEntities(requests);
        return ResponseEntity.ok(resources);
    }

    @PutMapping("/requests/{requestId}/accept")
    @Operation(summary = "Accept a connection request", description = "Accept a pending connection request. The target is the authenticated user if userId is omitted.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request accepted successfully"),
            @ApiResponse(responseCode = "400", description = "Request not found or not pending, or the user is not its target")
    })
    public ResponseEntity<ConnectionResource> acceptRequest(@Parameter(description = "Request id", example = "1") @PathVariable Long requestId,
            @Parameter(description = "User id", example = "2") @RequestParam(required = false) Long userId) {
        var actingUserId = actingUserId(userId);
        var connection = connectionCommandService
                .acceptRequest(new AcceptConnectionRequestCommand(requestId, actingUserId));
        var resource = ConnectionResourceFromEntityAssembler.toResourceFromEntity(connection, actingUserId,
                usersContextFacade.findByIds(List.of(connection.getOtherUserId(actingUserId))));
        return ResponseEntity.ok(resource);
    }

    @DeleteMapping("/requests/{requestId}/reject")
    @Operation(summary = "Reject a connection request", description = "Reject a pending connection request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request rejected successfully"),
            @ApiResponse(responseCode = "400", description = "Request not found or not pending", content = @Content)
    })
    public ResponseEntity<Void> rejectRequest(@Parameter(description = "Request id", example = "1") @PathVariable Long requestId) {
        connectionCommandService.rejectRequest(new RejectConnectionRequestCommand(requestId));
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @Operation(summary = "Get user connections", description = "Retrieve all connections for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connections found"),
            @ApiResponse(responseCode = "404", description = "No connections found")
    })
    public ResponseEntity<List<ConnectionResource>> getUserConnections(@Parameter(description = "User id", example = "2") @RequestParam Long userId) {
        var connections = connectionQueryService.getUserConnections(userId);

        if (connections.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var resources = ConnectionResourceFromEntityAssembler.toResourcesFromEntities(connections, userId,
                usersContextFacade.findByIds(connections.stream().map(c -> c.getOtherUserId(userId)).toList()));
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/check")
    @Operation(summary = "Check if users are connected", description = "Check if two users are connected")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connection status retrieved")
    })
    public ResponseEntity<Boolean> areConnected(@Parameter(description = "First user id", example = "1") @RequestParam Long userId1, @Parameter(description = "Second user id", example = "2") @RequestParam Long userId2) {
        var connected = connectionQueryService.areConnected(userId1, userId2);
        return ResponseEntity.ok(connected);
    }

    /** The mobile app does not send who performs the operation: it is the authenticated user. */
    private Long actingUserId(Long requestedUserId) {
        if (requestedUserId != null) {
            return requestedUserId;
        }
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
