package com.staybits.gigmapapi.communities.interfaces.rest.transform;

import com.staybits.gigmapapi.communities.domain.model.commands.AddReactionCommand;
import com.staybits.gigmapapi.communities.domain.model.valueobjects.ReactionEmoji;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.CreateReactionResource;

public class CreateReactionCommandFromResourceAssembler {
    public static AddReactionCommand toCommandFromResource(Long threadId, Long commentId, CreateReactionResource resource) {
        return new AddReactionCommand(
            threadId,
            commentId,
            resource.userId(),
            toEmoji(resource.emoji())
        );
    }

    private static ReactionEmoji toEmoji(String emoji) {
        if (emoji == null) {
            throw new IllegalArgumentException("Emoji is required");
        }
        return ReactionEmoji.valueOf(emoji.toUpperCase());
    }
}
