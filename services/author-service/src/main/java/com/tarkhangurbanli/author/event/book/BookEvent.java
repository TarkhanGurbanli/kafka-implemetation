package com.tarkhangurbanli.author.event.book;

import com.tarkhangurbanli.author.event.enums.EventType;

import java.time.LocalDateTime;

public record BookEvent(
         Long bookId,
         String title,
         String isbn,
         Long authorId,
         Integer publishYear,
         EventType eventType,
         LocalDateTime timestamp
) {
}
