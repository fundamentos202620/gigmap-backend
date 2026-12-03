package com.staybits.gigmapapi.iam.domain.model.commands;

import com.staybits.gigmapapi.iam.domain.model.valueobjects.Role;

public record UpdateUserCommand(Long userId, String email, String username, String name, Role role, String imagenUrl, String descripcion, String bannerUrl, String generoMusical, String sitioWeb, String spotifyUrl, String instagramUrl, String youtubeUrl) {
}
