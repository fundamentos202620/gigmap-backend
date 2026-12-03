package com.staybits.gigmapapi.iam.interfaces.rest;

import com.staybits.gigmapapi.iam.domain.model.aggregates.User;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUsersByIdsQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetAllUsersQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetFollowedArtistsByUserIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserByIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserDetailsByIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUsersByCommunityIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.IsUserFollowingArtistQuery;
import com.staybits.gigmapapi.iam.domain.model.commands.FollowArtistCommand;
import com.staybits.gigmapapi.iam.domain.model.commands.UnfollowArtistCommand;
import com.staybits.gigmapapi.iam.domain.services.UserCommandService;
import com.staybits.gigmapapi.iam.domain.services.UserQueryService;
import com.staybits.gigmapapi.iam.interfaces.rest.resources.UpdateUserResource;
import com.staybits.gigmapapi.iam.interfaces.rest.resources.UserDetailsResource;
import com.staybits.gigmapapi.iam.interfaces.rest.resources.UserResource;
import com.staybits.gigmapapi.iam.interfaces.rest.transform.UpdateUserCommandFromResourceAssembler;
import com.staybits.gigmapapi.iam.interfaces.rest.transform.UserDetailsResourceFromEntityAssembler;
import com.staybits.gigmapapi.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * This class is a REST controller that exposes the users resource.
 * It includes the following operations:
 * - GET /api/v1/users: returns all the users
 * - GET /api/v1/users/{userId}: returns the user with the given id
 **/
@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "Available User Endpoints")
public class UsersController {
    private final UserQueryService userQueryService;
    private final UserCommandService userCommandService;

    public UsersController(UserQueryService userQueryService, UserCommandService userCommandService) {
        this.userQueryService = userQueryService;
        this.userCommandService = userCommandService;
    }

    /**
     * This method returns all the users.
     * @return a list of user resources
     * @see UserResource
     */
    @GetMapping
    @Operation(
        summary = "Get users",
        description = "Get all users, the users with the given ids, or users belonging to a specific community if communityId is provided."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Users retrieved successfully."),
        @ApiResponse(responseCode = "401", description = "Unauthorized.")
    })
    public ResponseEntity<List<UserResource>> getUsers(@Parameter(description = "Community id", example = "1") @RequestParam(required = false) Long communityId,
                                                       @Parameter(description = "User ids", example = "1,2") @RequestParam(required = false) List<Long> ids) {
        List<User> users;

        if (ids != null) {
            users = userQueryService.handle(new GetUsersByIdsQuery(ids));
        } else if (communityId != null) {
            users = userQueryService.handle(new GetUsersByCommunityIdQuery(communityId));
        } else {
            users = userQueryService.handle(new GetAllUsersQuery());
        }

        var userResources = users.stream()
            .map(UserResourceFromEntityAssembler::toResourceFromEntity)
            .toList();

        return ResponseEntity.ok(userResources);
    }

    /**
     * This method returns the user with the given id.
     * @param userId the user id
     * @return the user resource with the given id
     * @throws RuntimeException if the user is not found
     * @see UserResource
     */
    @GetMapping(value = "/{userId}")
    @Operation(summary = "Get user by id", description = "Get the user with the given id.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User retrieved successfully."),
            @ApiResponse(responseCode = "404", description = "User not found."),
            @ApiResponse(responseCode = "401", description = "Unauthorized.")})
    public ResponseEntity<UserResource> getUserById(@Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        var getUserByIdQuery = new GetUserByIdQuery(userId);
        var user = userQueryService.handle(getUserByIdQuery);
        if (user.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var userResource = UserResourceFromEntityAssembler.toResourceFromEntity(user.get());
        return ResponseEntity.ok(userResource);
    }

    @GetMapping(value = "/{userId}/details")
    @Operation(summary = "Get user details by id", description = "Get the user details with the given id.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User details retrieved successfully."),
            @ApiResponse(responseCode = "404", description = "User not found."),
            @ApiResponse(responseCode = "401", description = "Unauthorized.")})
    public ResponseEntity<UserDetailsResource> getUserDetailsById(@Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        var getUserDetailsByIdQuery = new GetUserDetailsByIdQuery(userId);
        var user = userQueryService.handle(getUserDetailsByIdQuery);
        if (user.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var userDetailsResource = UserDetailsResourceFromEntityAssembler.toResourceFromEntity(user.get());
        return ResponseEntity.ok(userDetailsResource);
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user", description = "Update user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResource> updateUser(@RequestBody UpdateUserResource resource, @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        var updateUserCommand = UpdateUserCommandFromResourceAssembler.toCommandFromResource(resource, userId);
        var updatedUser = userCommandService.handle(updateUserCommand);
        if (updatedUser.isEmpty()) return ResponseEntity.notFound().build();
        var updatedUserEntity = updatedUser.get();
        var updatedUserResource = UserResourceFromEntityAssembler.toResourceFromEntity(updatedUserEntity);
        return ResponseEntity.ok(updatedUserResource);
    }

    @PutMapping("/{userId}/follow/{artistId}")
    @Operation(summary = "Follow artist", description = "A user (fan) follows an artist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Artist followed successfully"),
            @ApiResponse(responseCode = "400", description = "Fan or artist not found")
    })
    public ResponseEntity<Void> followArtist(@Parameter(description = "User id", example = "1") @PathVariable Long userId, @Parameter(description = "Artist id", example = "2") @PathVariable Long artistId) {
        try {
            var followCommand = new FollowArtistCommand(userId, artistId);
            userCommandService.handle(followCommand);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{userId}/unfollow/{artistId}")
    @Operation(summary = "Unfollow artist", description = "A user unfollows an artist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Artist unfollowed successfully"),
            @ApiResponse(responseCode = "400", description = "Fan or artist not found")
    })
    public ResponseEntity<Void> unfollowArtist(@Parameter(description = "User id", example = "1") @PathVariable Long userId, @Parameter(description = "Artist id", example = "2") @PathVariable Long artistId) {
        try {
            var unfollowCommand = new UnfollowArtistCommand(userId, artistId);
            userCommandService.handle(unfollowCommand);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{userId}/following/{artistId}")
    @Operation(summary = "Check if user is following artist", description = "Returns whether the user is following the artist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns true or false"),
            @ApiResponse(responseCode = "404", description = "User or artist not found")
    })
    public ResponseEntity<Boolean> isFollowingArtist(@Parameter(description = "User id", example = "1") @PathVariable Long userId, @Parameter(description = "Artist id", example = "2") @PathVariable Long artistId) {
        var query = new IsUserFollowingArtistQuery(userId, artistId);
        boolean isFollowing = userQueryService.handle(query);
        return ResponseEntity.ok(isFollowing);
    }

    @GetMapping("/{userId}/following")
    @Operation(summary = "Get followed artists", description = "Returns all artists followed by the user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Followed artists retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<UserResource>> getFollowedArtists(@Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        var query = new GetFollowedArtistsByUserIdQuery(userId);
        var followedArtists = userQueryService.handle(query);
        var resources = followedArtists.stream()
            .map(UserResourceFromEntityAssembler::toResourceFromEntity)
            .toList();
        return ResponseEntity.ok(resources);
    }
}
