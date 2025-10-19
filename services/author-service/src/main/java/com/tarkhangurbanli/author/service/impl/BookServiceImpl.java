package com.tarkhangurbanli.author.service.impl;

import com.tarkhangurbanli.author.event.book.BookEvent;
import com.tarkhangurbanli.author.exception.BookNotFoundException;
import com.tarkhangurbanli.author.model.entity.Book;
import com.tarkhangurbanli.author.repository.BookRepository;
import com.tarkhangurbanli.author.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Override
    public void createBook(BookEvent event) {
        log.info("Creating book: {}", event);
        Book book = Book.builder()
                .id(event.bookId())
                .title(event.title())
                .isbn(event.isbn())
                .authorId(event.authorId())
                .publishYear(event.publishYear())
                .build();

        bookRepository.save(book);
        log.info("Book created in cache: {}", book.getId());
    }

    @Override
    public void updateBook(BookEvent event) {
        log.info("Updating book with id: {}", event.bookId());
        bookRepository.findById(event.bookId()).ifPresentOrElse(
                book -> {
                    book.setTitle(event.title());
                    book.setIsbn(event.isbn());
                    book.setAuthorId(event.authorId());
                    book.setPublishYear(event.publishYear());
                    bookRepository.save(book);
                    log.info("Book updated in cache: {}", book.getId());
                },
                () -> {
                    log.warn("Book not found in cache for update: {}", event.bookId());
                    createBook(event);
                }
        );
    }

    @Override
    public void deleteBook(BookEvent event) {
        bookRepository.findById(event.bookId()).ifPresentOrElse(
                book -> {
                    bookRepository.delete(book);
                    log.info("Book deleted from cache: {}", event.bookId());
                },
                () -> {
                    log.warn("Book not found in cache for delete: {}", event.bookId());
                    throw new BookNotFoundException("Book not found with ID: " + event.bookId());
                }
        );
    }

}
