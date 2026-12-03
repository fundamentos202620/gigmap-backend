package com.staybits.gigmapapi.communities.interfaces.rest.transform;

import java.util.List;

import com.staybits.gigmapapi.communities.domain.model.aggregates.Community;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Post;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.CommunityResource;

public class CommunityResourceFromEntityAssembler {
    private static List<Long> getPostIds(List<Post> posts) {
        return posts.stream().map(Post::getId).toList();
    }

    public static CommunityResource toResourceFromEntity(Community entity) {
        return new CommunityResource(entity.getId(), entity.getName(), entity.getDescription(), entity.getImageUrl(), entity.getGenre(), getPostIds(entity.getPosts()), List.copyOf(entity.getMembers()));
    }
}
