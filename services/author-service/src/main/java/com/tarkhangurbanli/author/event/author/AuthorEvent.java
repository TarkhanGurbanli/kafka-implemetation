package com.tarkhangurbanli.author.event.author;

import com.tarkhangurbanli.author.event.enums.EventType;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AuthorEvent(
         Long authorId,
         String name,
         String email,
         String bio,
         EventType eventType,
         LocalDateTime timestamp
) {
}
