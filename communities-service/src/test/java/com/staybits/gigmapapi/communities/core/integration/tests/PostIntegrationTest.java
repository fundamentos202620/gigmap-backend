package com.staybits.gigmapapi.communities.core.integration.tests;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.support.UserReferences;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Community;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Post;
import com.staybits.gigmapapi.communities.domain.model.commands.CreateCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.CreatePostCommand;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommunityRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.PostRepository;
import com.staybits.gigmapapi.communities.interfaces.rest.PostsController;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.CreatePostResource;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.PostResource;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.UpdatePostResource;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.NotificationsContextFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PostIntegrationTest {

    @Autowired
    private PostsController postsController;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @MockitoBean
    private UsersContextFacade usersContextFacade;

    @SuppressWarnings("removal")
    @MockBean
    private NotificationsContextFacade notificationsContextFacade;

    @Test
    void testCreatePost() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        Community community = communityRepository.save(new Community(new CreateCommunityCommand("Comm-" + uniqueSuffix, "Img", "Desc", "ROCK")));
        UserReference user = UserReferences.register(usersContextFacade, "FAN");

        CreatePostResource resource = new CreatePostResource("Content", "http://image.url", community.getId(), user.id());

        // Act
        ResponseEntity<PostResource> response = postsController.createPost(resource);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Content", response.getBody().content());

        // Verify in DB
        Optional<Post> post = postRepository.findById(response.getBody().id());
        assertTrue(post.isPresent());
        assertEquals("Content", post.get().getContent());
    }

    @Test
    void testGetAllPosts() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        Community community = communityRepository.save(new Community(new CreateCommunityCommand("Comm-" + uniqueSuffix, "Img", "Desc", "ROCK")));
        UserReference user = UserReferences.register(usersContextFacade, "FAN");
        postRepository.save(new Post(new CreatePostCommand("Post 1", "Img", community.getId(), user.id()), community, user.id()));

        // Act
        ResponseEntity<List<PostResource>> response = postsController.getAllPosts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().size() >= 1);
    }

    @Test
    void testUpdatePost() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        Community community = communityRepository.save(new Community(new CreateCommunityCommand("Comm-" + uniqueSuffix, "Img", "Desc", "ROCK")));
        UserReference user = UserReferences.register(usersContextFacade, "FAN");
        Post post = postRepository.save(new Post(new CreatePostCommand("Old Content", "Old Img", community.getId(), user.id()), community, user.id()));

        UpdatePostResource updateResource = new UpdatePostResource("New Content", "New Img");

        // Act
        ResponseEntity<PostResource> response = postsController.updatePost(post.getId(), updateResource);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("New Content", response.getBody().content());

        // Verify in DB
        Optional<Post> updatedPost = postRepository.findById(post.getId());
        assertTrue(updatedPost.isPresent());
        assertEquals("New Content", updatedPost.get().getContent());
    }

    @Test
    void testLikePost() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        Community community = communityRepository.save(new Community(new CreateCommunityCommand("Comm-" + uniqueSuffix, "Img", "Desc", "ROCK")));
        UserReference author = UserReferences.register(usersContextFacade, "FAN");
        UserReference liker = UserReferences.register(usersContextFacade, "FAN");
        Post post = postRepository.save(new Post(new CreatePostCommand("Content", "Img", community.getId(), author.id()), community, author.id()));

        // Act
        ResponseEntity<Void> response = postsController.likePost(post.getId(), liker.id());

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Verify in DB
        Post postWithLikes = postRepository.findById(post.getId()).get();
        assertTrue(postWithLikes.getLikedBy().contains(liker.id()));
    }
}
