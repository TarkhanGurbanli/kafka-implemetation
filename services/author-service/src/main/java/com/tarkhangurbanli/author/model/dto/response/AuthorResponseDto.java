package com.tarkhangurbanli.author.model.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AuthorResponseDto(
         Long id,
         String name,
         String email,
         String bio,
         LocalDateTime createdAt,
         LocalDateTime updatedAt
) {
}
