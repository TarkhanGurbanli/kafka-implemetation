package com.tarkhangurbanli.book.model.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BookResponseDto(
         Long id,
         String title,
         String isbn,
         Long authorId,
         Integer publishYear,
         LocalDateTime createdAt,
         LocalDateTime updatedAt
) {
}
