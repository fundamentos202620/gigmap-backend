package com.staybits.gigmapapi.communities.interfaces.rest.transform;

import java.util.List;

import com.staybits.gigmapapi.communities.domain.model.aggregates.Post;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.PostResource;

public class PostResourceFromEntityAssembler {
    public static PostResource toResourceFromEntity(Post post) {
        return new PostResource(post.getId(), post.getCommunity().getId(), post.getUserId(), post.getContent(), post.getImageUrl(), List.copyOf(post.getLikedBy()), 0);
    }
}
