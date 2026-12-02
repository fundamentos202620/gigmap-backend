package com.staybits.gigmapapi.communities.interfaces.rest.transform;

import com.staybits.gigmapapi.communities.domain.model.commands.AddCommentCommand;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.CreateCommentResource;

public class CreateCommentCommandFromResourceAssembler {
    public static AddCommentCommand toCommandFromResource(Long threadId, CreateCommentResource resource) {
        return new AddCommentCommand(threadId, resource.userId(), resource.content());
    }
}
