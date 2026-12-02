package com.staybits.gigmapapi.communities.domain.model.aggregates;

import java.util.LinkedHashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import java.util.ArrayList;
import java.util.List;

import com.staybits.gigmapapi.communities.domain.model.commands.CreateCommunityCommand;
import com.staybits.gigmapapi.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "communities")
public class Community extends AuditableAbstractAggregateRoot<Community> {
    private String name;
    private String imageUrl;
    private String description;
    private String genre;

    @OneToMany(mappedBy = "community", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Post> posts;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "community_members", joinColumns = @JoinColumn(name = "community_id"))
    @Column(name = "user_id", nullable = false)
    private Set<Long> members;

    public Community() {
        this.posts = new ArrayList<>();
        this.members = new LinkedHashSet<>();
    }

    public Community(CreateCommunityCommand command) {
        this();
        this.name = command.name();
        this.description = command.description();
        this.imageUrl = command.imageUrl();
        this.genre = command.genre();
    }
}
