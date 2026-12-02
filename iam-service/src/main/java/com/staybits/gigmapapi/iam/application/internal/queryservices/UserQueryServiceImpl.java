package com.staybits.gigmapapi.iam.application.internal.queryservices;

import com.staybits.gigmapapi.iam.domain.model.aggregates.User;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUsersByIdsQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetAllUsersQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetFollowedArtistsByUserIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserByIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserByUsernameQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUserDetailsByIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.GetUsersByCommunityIdQuery;
import com.staybits.gigmapapi.iam.domain.model.queries.IsUserFollowingArtistQuery;
import com.staybits.gigmapapi.iam.domain.services.UserQueryService;
import com.staybits.gigmapapi.iam.infrastructure.persistence.jpa.repositories.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of {@link UserQueryService} interface.
 */
@Service
public class UserQueryServiceImpl implements UserQueryService {
    private final UserRepository userRepository;

    /**
     * Constructor.
     *
     * @param userRepository {@link UserRepository} instance.
     */
    public UserQueryServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * This method is used to handle {@link GetAllUsersQuery} query.
     * @param query {@link GetAllUsersQuery} instance.
     * @return {@link List} of {@link User} instances.
     * @see GetAllUsersQuery
     */
    @Override
    public List<User> handle(GetAllUsersQuery query) {
        return userRepository.findAll();
    }

    /**
     * This method is used to handle {@link GetUserByIdQuery} query.
     * @param query {@link GetUserByIdQuery} instance.
     * @return {@link Optional} of {@link User} instance.
     * @see GetUserByIdQuery
     */
    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    /**
     * This method is used to handle {@link GetUserByUsernameQuery} query.
     * @param query {@link GetUserByUsernameQuery} instance.
     * @return {@link Optional} of {@link User} instance.
     * @see GetUserByUsernameQuery
     */
    @Override
    public Optional<User> handle(GetUserByUsernameQuery query) {
        return userRepository.findByUsername(query.username());
    }

    @Override
    public List<User> handle(GetUsersByCommunityIdQuery query) {
        // TODO: Implement when Communities module is created
        return List.of();
    }

    @Override
    public Optional<User> handle(GetUserDetailsByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    @Override
    public List<User> handle(GetFollowedArtistsByUserIdQuery query) {
        return userRepository.findFollowingArtistsByFanId(query.userId());
    }

    /**
     * Check if a user is following an artist.
     * @param query the {@link IsUserFollowingArtistQuery} query
     * @return true if the user is following the artist, false otherwise
     */
    @Override
    public boolean handle(IsUserFollowingArtistQuery query) {
        var fanOpt = userRepository.findById(query.fanId());
        var artistOpt = userRepository.findById(query.artistId());

        if (fanOpt.isEmpty() || artistOpt.isEmpty()) {
            return false;
        }

        var fan = fanOpt.get();
        var artist = artistOpt.get();

        return fan.isFollowing(artist);
    }

    @Override
    public List<User> handle(GetUsersByIdsQuery query) {
        return userRepository.findAllById(query.userIds());
    }
}
