package com.staybits.gigmapapi.communities.application.internal.outboundservices.acl;

public interface NotificationsContextFacade {
    void notifyAllUsersOfNewPost(Long postId, String postContent, String communityName, String username, Long userId);
    void notifyUserOfPostLike(Long authorId, String likerUsername, Long postId);
}