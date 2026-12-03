package com.staybits.gigmapapi.communities.interfaces.rest.transform;

import java.util.Map;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.communities.domain.model.entities.Comment;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.CommentResource;

public class CommentResourceFromEntityAssembler {
    public static CommentResource toResourceFromEntity(Comment comment, Map<Long, UserReference> authors) {
        var author = authors.get(comment.getUserId());
        return new CommentResource(
            comment.getId(),
            comment.getThread().getId(),
            comment.getUserId(),
            author != null ? author.username() : null,
            comment.getContent(),
            comment.getCreatedAt() != null ? comment.getCreatedAt().toString() : null
        );
    }
}
