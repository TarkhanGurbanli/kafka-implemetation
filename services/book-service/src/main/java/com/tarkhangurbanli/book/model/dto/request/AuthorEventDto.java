package com.tarkhangurbanli.book.model.dto.request;

public record AuthorEventDto(
         Long authorId,
         String name,
         String email,
         String bio
) {
}
