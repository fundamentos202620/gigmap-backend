package com.staybits.gigmapapi.communities.application.internal.commandservices;

import com.staybits.gigmapapi.communities.domain.model.commands.JoinCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.CreateCommunityCommand;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.ReactionRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommentRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.ThreadRepository;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.support.UserReferences;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Community;
import com.staybits.gigmapapi.communities.domain.model.commands.*;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommunityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CommunityCommandServiceImplTest {
        @Mock
        CommunityRepository communityRepository;
        @Mock
        UsersContextFacade usersContextFacade;
        @Mock
        ThreadRepository threadRepository;

        @Mock
        CommentRepository commentRepository;

        @Mock
        ReactionRepository reactionRepository;

        @InjectMocks
        CommunityCommandServiceImpl communityCommandServiceImpl;
        CreateCommunityCommand command = new CreateCommunityCommand("ComunidadTesting", "img", "La mejor", "ROCK");
        Community community = new Community(command);

        @Test
        void Test_CreateCommunity() {
                when(communityRepository.existsByName("ComunidadTesting")).thenReturn(false);
                when(communityRepository.save(any(Community.class))).thenReturn(community);
                var result = communityCommandServiceImpl.handle(command);
                assertEquals("ComunidadTesting", result.getName());
        }

        @Test
        void Test_UpdateCommunity() {

                Community community = new Community(command);

                UpdateCommunityCommand updateCommand = new UpdateCommunityCommand(
                                1L,
                                "NuevoNombre",
                                "img", "NuevaDescripcion",
                                "ROCK"
                );

                when(communityRepository.findById(1L))
                                .thenReturn(Optional.of(community));

                when(communityRepository.save(any(Community.class)))
                                .thenReturn(community);

                var result = communityCommandServiceImpl.handle(updateCommand);

                assertTrue(result.isPresent());

                assertEquals("NuevoNombre", result.get().getName());

                assertEquals("NuevaDescripcion",
                                result.get().getDescription());
        }

        @Test
        void Test_DeleteCommunity() {

                Community community = new Community(command);

                DeleteCommunityCommand deleteCommand = new DeleteCommunityCommand(1L);

                when(communityRepository.findById(1L))
                                .thenReturn(Optional.of(community));

                assertDoesNotThrow(() -> communityCommandServiceImpl.handle(deleteCommand));
        }

        @Test
        void Test_JoinCommunity() {

                Community community = new Community(command);

                UserReference user = UserReferences.fan(1L);

                JoinCommunityCommand joinCommand = new JoinCommunityCommand(1L, 1L);

                when(usersContextFacade.findById(1L))
                                .thenReturn(Optional.of(user));

                when(communityRepository.findById(1L))
                                .thenReturn(Optional.of(community));

                when(communityRepository.save(any(Community.class)))
                                .thenReturn(community);

                communityCommandServiceImpl.handle(joinCommand);

                assertTrue(community.getMembers().contains(user.id()));

        }

        @Test
        void Test_LeaveCommunity() {

                Community community = new Community(command);
                UserReference user = UserReferences.fan(1L);

                LeaveCommunityCommand leaveCommand = new LeaveCommunityCommand(1L, 1L);
                community.getMembers().add(user.id());

                when(usersContextFacade.findById(1L)).thenReturn(Optional.of(user));
                when(communityRepository.findById(1L)).thenReturn(Optional.of(community));

                when(communityRepository.save(any(Community.class)))
                                .thenReturn(community);

                communityCommandServiceImpl.handle(leaveCommand);

                assertFalse(community.getMembers().contains(user.id()));
        }

        @Test
        void Test_CreateCommunity_WithBlankName() {
                assertThrows(IllegalArgumentException.class,
                                () -> communityCommandServiceImpl.handle(new CreateCommunityCommand(" ", "img", "desc", "ROCK")));
        }

        @Test
        void Test_JoinCommunity_WithUnknownUser() {
                when(usersContextFacade.findById(1L)).thenReturn(Optional.empty());

                assertThrows(IllegalArgumentException.class,
                                () -> communityCommandServiceImpl.handle(new JoinCommunityCommand(1L, 1L)));
        }
}
