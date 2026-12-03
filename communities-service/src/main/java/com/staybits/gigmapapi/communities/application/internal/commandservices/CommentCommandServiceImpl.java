package com.staybits.gigmapapi.communities.application.internal.commandservices;

import org.springframework.stereotype.Service;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.domain.model.commands.AddCommentCommand;
import com.staybits.gigmapapi.communities.domain.model.entities.Comment;
import com.staybits.gigmapapi.communities.domain.services.CommentCommandService;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommentRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.ThreadRepository;

@Service
public class CommentCommandServiceImpl implements CommentCommandService {
    private final ThreadRepository threadRepository;
    private final UsersContextFacade usersContextFacade;
    private final CommentRepository commentRepository;

    public CommentCommandServiceImpl(ThreadRepository threadRepository, UsersContextFacade usersContextFacade,
            CommentRepository commentRepository) {
        this.threadRepository = threadRepository;
        this.usersContextFacade = usersContextFacade;
        this.commentRepository = commentRepository;
    }

    @Override
    public Comment handle(AddCommentCommand command) {
        var thread = threadRepository.findById(command.threadId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Thread with id " + command.threadId() + " does not exist"));
        var user = usersContextFacade.findById(command.userId())
                .orElseThrow(
                        () -> new IllegalArgumentException("User with id " + command.userId() + " does not exist"));

        var comment = new Comment(command.content(), user.id(), thread);

        try {
            return commentRepository.save(comment);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to create comment: " + e.getMessage(), e);
        }
    }
}
