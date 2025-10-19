package com.tarkhangurbanli.book.event.book;

import com.tarkhangurbanli.book.event.enums.EventType;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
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
