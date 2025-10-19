package com.tarkhangurbanli.author.event.book;

public record BookEventDto(
         Long bookId,
         String title,
         String isbn,
         Long authorId,
         Integer publishYear
) {
}
