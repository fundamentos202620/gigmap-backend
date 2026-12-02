package com.staybits.gigmapapi.iam.domain.services;

import com.staybits.gigmapapi.iam.domain.model.aggregates.User;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUsersByIdsQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetAllUsersQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetFollowedArtistsByUserIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserByIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserByUsernameQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserDetailsByIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUsersByCommunityIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.IsUserFollowingArtistQuery;

import java.util.List;
import java.util.Optional;

/**
 * User query service
 * <p>
 *     This interface represents the service to handle user queries.
 * </p>
 */
public interface UserQueryService {
    /**
     * Handle get all users query
     * @param query the {@link GetAllUsersQuery} query
     * @return a list of {@link User} entities
     */
    List<User> handle(GetAllUsersQuery query);

    /**
     * Handle get user by id query
     * @param query the {@link GetUserByIdQuery} query
     * @return an {@link Optional} of {@link User} entity
     */
    Optional<User> handle(GetUserByIdQuery query);

    /**
     * Handle get user by username query
     * @param query the {@link GetUserByUsernameQuery} query
     * @return an {@link Optional} of {@link User} entity
     */
    Optional<User> handle(GetUserByUsernameQuery query);

    List<User> handle(GetUsersByCommunityIdQuery query);

    Optional<User> handle(GetUserDetailsByIdQuery query);

    /**
     * Check if a user is following an artist
     * @param query the {@link IsUserFollowingArtistQuery} query
     * @return true if the user is following the artist, false otherwise
     */
    boolean handle(IsUserFollowingArtistQuery query);

    /**
     * Get all artists followed by a user
     * @param query the {@link GetFollowedArtistsByUserIdQuery} query
     * @return the list of followed artists
     */
    List<User> handle(GetFollowedArtistsByUserIdQuery query);

    /**
     * Returns the users whose ids are contained in the query.
     */
    List<User> handle(GetUsersByIdsQuery query);
}
