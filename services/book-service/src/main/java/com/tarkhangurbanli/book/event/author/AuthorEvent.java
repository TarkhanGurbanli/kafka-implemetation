package com.tarkhangurbanli.book.event.author;

import com.tarkhangurbanli.book.event.enums.EventType;

import java.time.LocalDateTime;

public record AuthorEvent(
         Long authorId,
         String name,
         String email,
         String bio,
         EventType eventType,
         LocalDateTime timestamp
) {
}
