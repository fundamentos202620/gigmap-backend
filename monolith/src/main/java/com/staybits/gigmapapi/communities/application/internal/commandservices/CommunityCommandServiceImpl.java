package com.staybits.gigmapapi.communities.application.internal.commandservices;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.staybits.gigmapapi.iam.interfaces.acl.UserReference;
import com.staybits.gigmapapi.iam.interfaces.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Community;
import com.staybits.gigmapapi.communities.domain.model.commands.CreateCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.DeleteCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.JoinCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.LeaveCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.UpdateCommunityCommand;
import com.staybits.gigmapapi.communities.domain.services.CommunityCommandService;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommunityRepository;

@Service
public class CommunityCommandServiceImpl implements CommunityCommandService {
    private final CommunityRepository communityRepository;
    private final UsersContextFacade usersContextFacade;

    public CommunityCommandServiceImpl(CommunityRepository communityRepository, UsersContextFacade usersContextFacade) {
        this.communityRepository = communityRepository;
        this.usersContextFacade = usersContextFacade;
    }

    @Override
    public Community handle(CreateCommunityCommand command) {
        if (communityRepository.existsByName(command.name()))
            throw new IllegalArgumentException("Community with name " + command.name() + " already exists");

        var community = new Community(command);

        try {
            communityRepository.save(community);
        } catch (Exception e){
            throw new IllegalArgumentException("Failed to create community " + e.getMessage());
        }

        return community;
    }

    @Override
    public Optional<Community> handle(UpdateCommunityCommand command) {
        Optional<Community> optionalCommunity = communityRepository.findById(command.id());

        if (optionalCommunity.isPresent()) {
            Community community = optionalCommunity.get();

            community.setName(command.name());
            community.setDescription(command.description());
            community.setGenre(command.genre());
            community.setUpdatedAt(LocalDateTime.now());

            try {
                communityRepository.save(community);
            } catch (Exception e){
                throw new IllegalArgumentException("Failed to update community " + e.getMessage());
            }

            return Optional.of(community);
        }

        return Optional.empty();
    }

    @Override
    public void handle(DeleteCommunityCommand command) {
        Optional<Community> optionalCommunity = communityRepository.findById(command.id());

        if (optionalCommunity.isPresent()) {
            try {
                communityRepository.deleteById(command.id());
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to delete community: " + e.getMessage());
            }
        } else {
            throw new IllegalArgumentException("Community with ID " + command.id() + " was not found.");
        }
    }

    @Override
    public void handle(JoinCommunityCommand command) {
        UserReference user = usersContextFacade.findById(command.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Community community = communityRepository.findById(command.communityId())
                .orElseThrow(() -> new RuntimeException("Community not found"));

        boolean alreadyMember = community.getMembers().contains(user.id());

        if (alreadyMember) {
            throw new IllegalArgumentException("User is already a member of this community");
        }

        community.getMembers().add(user.id());

        try {
            communityRepository.save(community);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to join community: " + e.getMessage());
        }
    }

    @Override
    public void handle(LeaveCommunityCommand command) {
        UserReference user = usersContextFacade.findById(command.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Community community = communityRepository.findById(command.communityId())
                .orElseThrow(() -> new RuntimeException("Community not found"));

        boolean isMember = community.getMembers().contains(user.id());

        if (!isMember) {
            throw new IllegalArgumentException("User is not a member of this community");
        }
        
        community.getMembers().remove(user.id());

        try {
            communityRepository.save(community);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to leave community: " + e.getMessage());
        }
    }
}
