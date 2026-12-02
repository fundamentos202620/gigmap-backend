package com.staybits.gigmapapi.communities.application.internal.commandservices;

import com.staybits.gigmapapi.communities.domain.events.PostCreatedEvent;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.support.UserReferences;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Community;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Post;
import com.staybits.gigmapapi.communities.domain.model.commands.*;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommunityRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.PostRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostCommandServiceImplTest {

    @Mock
    CommunityRepository communityRepository;

    @Mock
    PostRepository postRepository;

    @Mock
    UsersContextFacade usersContextFacade;

    @Mock
    ApplicationEventPublisher eventPublisher;

    @InjectMocks
    PostCommandServiceImpl postCommandServiceImpl;


    @Test
    void Test_CreatePost() {

        Community community = mock(Community.class);

        UserReference user = UserReferences.fan(1L);

        CreatePostCommand command =
                new CreatePostCommand(
                        "Hola mundo",
                        "img",
                        1L,
                        1L
                );

        when(communityRepository.findById(1L))
                .thenReturn(Optional.of(community));

        when(usersContextFacade.findById(1L))
                .thenReturn(Optional.of(user));

        when(postRepository.save(any(Post.class)))
                .thenAnswer(i -> {
                    Post saved = i.getArgument(0);
                    saved.setId(7L);
                    return saved;
                });

        Post result = postCommandServiceImpl.handle(command);

        assertEquals("Hola mundo", result.getContent());
        ArgumentCaptor<PostCreatedEvent> event = ArgumentCaptor.forClass(PostCreatedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertEquals(7L, event.getValue().getPostId());
    }


    @Test
    void Test_LikePost() {

        UserReference user = UserReferences.fan(1L);

        Post post = mock(Post.class);

        when(post.getLikedBy()).thenReturn(new java.util.HashSet<>());
        when(post.getUserId()).thenReturn(2L);

        LikePostCommand command = new LikePostCommand(1L,1L);

        when(usersContextFacade.findById(1L))
                .thenReturn(Optional.of(user));

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        postCommandServiceImpl.handle(command);

        assertTrue(post.getLikedBy().contains(user.id()));
    }


    @Test
    void Test_UnlikePost() {

        UserReference user = UserReferences.fan(1L);

        Post post = mock(Post.class);

        java.util.Set<Long> likedUsers = new java.util.HashSet<>();
        likedUsers.add(user.id());


        when(post.getLikedBy()).thenReturn(likedUsers);

        UnlikePostCommand command = new UnlikePostCommand(1L,1L);

        when(usersContextFacade.findById(1L))
                .thenReturn(Optional.of(user));

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        postCommandServiceImpl.handle(command);

        assertFalse(post.getLikedBy().contains(user.id()));
    }


    @Test
    void Test_UpdatePost() {

        Community community = mock(Community.class);

        UserReference user = UserReferences.fan(1L);

        CreatePostCommand createCommand =
                new CreatePostCommand(
                        "Contenido viejo",
                        "img1",
                        1L,
                        1L
                );

        Post post = new Post(createCommand, community, user.id());

        UpdatePostCommand updateCommand =
                new UpdatePostCommand(
                        1L,
                        "Contenido nuevo",
                        "img2"
                );

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        when(postRepository.save(any(Post.class)))
                .thenReturn(post);

        Optional<Post> result =
                postCommandServiceImpl.handle(updateCommand);

        assertTrue(result.isPresent());
        assertEquals("Contenido nuevo", result.get().getContent());
    }


    @Test
    void Test_DeletePost() {

        Community community = mock(Community.class);

        UserReference user = UserReferences.fan(1L);

        CreatePostCommand createCommand =
                new CreatePostCommand(
                        "Contenido",
                        "img",
                        1L,
                        1L
                );

        Post post = new Post(createCommand, community, user.id());

        DeletePostCommand command =
                new DeletePostCommand(1L);

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        assertDoesNotThrow(() ->
                postCommandServiceImpl.handle(command)
        );

        verify(postRepository).delete(post);
    }

    @Test
    void Test_LikePost_WithUnknownUser() {
        when(usersContextFacade.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> postCommandServiceImpl.handle(new LikePostCommand(1L, 1L)));
    }
}
