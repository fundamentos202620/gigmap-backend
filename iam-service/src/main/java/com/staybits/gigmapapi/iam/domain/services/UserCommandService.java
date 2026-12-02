package com.staybits.gigmapapi.iam.domain.services;
import com.staybits.gigmapapi.iam.domain.model.commands.FollowArtistCommand;
import com.staybits.gigmapapi.iam.domain.model.commands.UnfollowArtistCommand;
import com.staybits.gigmapapi.iam.domain.model.aggregates.User;
import com.staybits.gigmapapi.iam.domain.model.commands.UpdateUserCommand;

import java.util.Optional;

/**
 * User command service
 * <p>
 *     This interface represents the service to handle user commands.
 *     Authentication (SignIn/SignUp) is now handled by Auth0.
 * </p>
 */
public interface UserCommandService {
    /**
     * Handle update user command
     * @param command the {@link UpdateUserCommand} command
     * @return an {@link Optional} of {@link User} entity
     */
    void handle(FollowArtistCommand command);

    void handle(UnfollowArtistCommand command);

    Optional<User> handle(UpdateUserCommand command);
}
