package com.tarkhangurbanli.book.service;

import com.tarkhangurbanli.book.event.author.AuthorEvent;

public interface AuthorService {
    void create(AuthorEvent event);
    void update(AuthorEvent event);
    void delete(AuthorEvent event);
}
