package com.staybits.gigmapapi.communities.application.internal.commandservices;

import com.staybits.gigmapapi.communities.domain.events.PostCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Post;
import com.staybits.gigmapapi.communities.domain.model.commands.CreatePostCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.DeletePostCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.LikePostCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.UnlikePostCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.UpdatePostCommand;
import com.staybits.gigmapapi.communities.domain.services.PostCommandService;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommunityRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.PostRepository;

@Service
public class PostCommandServiceImpl implements PostCommandService {
    private final CommunityRepository communityRepository;
    private final PostRepository postRepository;
    private final UsersContextFacade usersContextFacade;
    private final ApplicationEventPublisher eventPublisher;

    public PostCommandServiceImpl(CommunityRepository communityRepository, PostRepository postRepository,
            UsersContextFacade usersContextFacade, ApplicationEventPublisher eventPublisher) {
        this.communityRepository = communityRepository;
        this.postRepository = postRepository;
        this.usersContextFacade = usersContextFacade;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Post handle(CreatePostCommand command) {
        var community = communityRepository.findById(command.communityId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Community with id " + command.communityId() + " does not exist"));

        var user = usersContextFacade.findById(command.userId())
                .orElseThrow(
                        () -> new IllegalArgumentException("User with id " + command.userId() + " does not exist"));

        var post = new Post(command, community, user.id());

        Post savedPost;
        try {
            savedPost = postRepository.save(post);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to create post: " + e.getMessage(), e);
        }
        // Published after saving, so that the event carries the generated id
        eventPublisher.publishEvent(new PostCreatedEvent(savedPost.getId(), savedPost.getContent(),
                community.getName(), user.username(), user.id()));
        return savedPost;
    }

    @Override
    public void handle(LikePostCommand command) {
        UserReference user = usersContextFacade.findById(command.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Post post = postRepository.findById(command.postId())
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        boolean alreadyLiked = post.getLikedBy().contains(user.id());

        if (alreadyLiked) {
            throw new IllegalArgumentException("User has already liked this post");
        }

        post.getLikedBy().add(user.id());

        // Notify author if they are not the one liking the post
        if (!post.getUserId().equals(user.id())) {
            post.registerLikedEvent(user.username());
        }

        try {
            postRepository.saveAndFlush(post);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to like post: " + e.getMessage());
        }
    }

    @Override
    public void handle(UnlikePostCommand command) {
        UserReference user = usersContextFacade.findById(command.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Post post = postRepository.findById(command.postId())
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        boolean hasLiked = post.getLikedBy().contains(user.id());

        if (!hasLiked) {
            throw new IllegalArgumentException("User has not liked this post");
        }

        post.getLikedBy().remove(user.id());

        try {
            postRepository.saveAndFlush(post);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to unlike post: " + e.getMessage());
        }
    }

    @Override
    public Optional<Post> handle(UpdatePostCommand command) {
        var existingPost = postRepository.findById(command.id());
        if (existingPost.isEmpty())
            return Optional.empty();

        var post = existingPost.get();

        post.setContent(command.content());
        post.setImageUrl(command.imageUrl());
        post.setUpdatedAt(LocalDateTime.now());

        var updatedPost = postRepository.save(post);
        return Optional.of(updatedPost);
    }

    @Override
    public void handle(DeletePostCommand command) {
        var existingPost = postRepository.findById(command.id());

        if (existingPost.isEmpty())
            throw new IllegalArgumentException("Post with ID " + command.id() + " was not found.");

        postRepository.delete(existingPost.get());
    }
}
