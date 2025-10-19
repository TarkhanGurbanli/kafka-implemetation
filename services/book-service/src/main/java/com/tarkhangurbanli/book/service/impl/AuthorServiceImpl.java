package com.tarkhangurbanli.book.service.impl;

import com.tarkhangurbanli.book.event.author.AuthorEvent;
import com.tarkhangurbanli.book.exception.AuthorNotFoundException;
import com.tarkhangurbanli.book.model.entity.Author;
import com.tarkhangurbanli.book.repository.AuthorRepository;
import com.tarkhangurbanli.book.service.AuthorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    @Override
    public void create(AuthorEvent event) {
        Author author = Author.builder()
                .id(event.authorId())
                .name(event.name())
                .email(event.email())
                .bio(event.bio())
                .build();

        authorRepository.save(author);
        log.info("Author created in cache: {}", author.getId());
    }

    @Override
    public void update(AuthorEvent event) {
        authorRepository.findById(event.authorId()).ifPresentOrElse(
                author -> {
                    author.setName(event.name());
                    author.setEmail(event.email());
                    author.setBio(event.bio());
                    authorRepository.save(author);
                    log.info("Author updated in cache: {}", author.getId());
                },
                () -> {
                    log.warn("Author not found in cache for update: {}", event.authorId());
                    create(event);
                }
        );
    }

    @Override
    public void delete(AuthorEvent event) {
        authorRepository.findById(event.authorId()).ifPresentOrElse(
                author -> {
                    authorRepository.delete(author);
                    log.info("Author deleted from cache: {}", event.authorId());
                },
                () -> {
                    log.warn("Author not found in cache for delete: {}", event.authorId());
                    throw new AuthorNotFoundException("Author not found with ID: " + event.authorId());
                }
        );
    }
}
