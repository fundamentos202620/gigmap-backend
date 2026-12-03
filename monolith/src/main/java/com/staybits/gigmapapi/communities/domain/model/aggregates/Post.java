package com.staybits.gigmapapi.communities.domain.model.aggregates;

import java.util.LinkedHashSet;
import java.util.Set;
import jakarta.persistence.FetchType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Column;
import java.util.ArrayList;
import java.util.List;

import com.staybits.gigmapapi.communities.domain.events.PostCreatedEvent;
import com.staybits.gigmapapi.communities.domain.events.PostLikedEvent;
import com.staybits.gigmapapi.communities.domain.model.commands.CreatePostCommand;
import com.staybits.gigmapapi.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Post extends AuditableAbstractAggregateRoot<Post> {
    private String content;

    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "community_id", nullable = false)
    private Community community;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ElementCollection
    @CollectionTable(name = "user_likes", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "user_id", nullable = false)
    private Set<Long> likedBy = new LinkedHashSet<>();

    public Post() {}

    public void registerLikedEvent(String likerUsername) {
        this.registerEvent(new PostLikedEvent(this.getId(), likerUsername, this.userId));
    }

    public Post(CreatePostCommand command, Community community, Long userId, String username) {
        this.content = command.content();
        this.imageUrl = command.imageUrl();
        this.community = community;
        this.userId = userId;

        registerEvent(new PostCreatedEvent(this.getId(), this.content, this.community.getName(), username, this.userId));
    }
}
