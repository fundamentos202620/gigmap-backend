package com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl;

/**
 * Read-only representation of a user owned by the IAM microservice.
 */
public record UserReference(Long id, String email, String username, String name, String role, String image,
                            String bannerUrl, String generoMusical, String sitioWeb, String spotifyUrl,
                            String instagramUrl, String youtubeUrl) {

    public boolean hasArtistRole() {
        return "ARTIST".equals(role);
    }
}
