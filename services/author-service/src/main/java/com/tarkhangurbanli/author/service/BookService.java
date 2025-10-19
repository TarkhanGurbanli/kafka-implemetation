package com.tarkhangurbanli.author.service;

import com.tarkhangurbanli.author.event.book.BookEvent;

public interface BookService {
    void createBook(BookEvent event);

    void updateBook(BookEvent event);

    void deleteBook(BookEvent event);
}
