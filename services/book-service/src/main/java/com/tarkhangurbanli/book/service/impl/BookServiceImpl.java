package com.tarkhangurbanli.book.service.impl;

import com.tarkhangurbanli.book.event.book.BookEvent;
import com.tarkhangurbanli.book.event.enums.EventType;
import com.tarkhangurbanli.book.exception.BookNotFoundException;
import com.tarkhangurbanli.book.exception.InvalidBookDataException;
import com.tarkhangurbanli.book.kafka.producer.KafkaProducerService;
import com.tarkhangurbanli.book.model.dto.request.BookRequestDto;
import com.tarkhangurbanli.book.model.dto.response.BookResponseDto;
import com.tarkhangurbanli.book.model.entity.Book;
import com.tarkhangurbanli.book.repository.BookRepository;
import com.tarkhangurbanli.book.service.BookService;
import com.tarkhangurbanli.book.validator.BookValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final KafkaProducerService kafkaProducerService;
    private final BookValidator bookValidator;

    @Value("${kafka.topics.book-events}")
    private String bookEventsTopic;

    @Transactional
    public BookResponseDto createBook(BookRequestDto request) {
        log.info("Creating book: {}", request);

        bookValidator.validateBookRequest(request);

        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new InvalidBookDataException("Book with ISBN " + request.isbn() + " already exists");
        }

        Book book = Book.builder()
                .title(request.title())
                .isbn(request.isbn())
                .authorId(request.authorId())
                .publishYear(request.publishYear())
                .build();

        Book savedBook = bookRepository.save(book);
        log.info("Book created successfully with id: {}", savedBook.getId());

        // Publish event to Kafka
        BookEvent event = buildBookEvent(savedBook, EventType.CREATED);
        kafkaProducerService.publishEvent(bookEventsTopic, savedBook.getId().toString(), event);

        return mapToResponseDto(savedBook);
    }

    @Transactional
    public BookResponseDto updateBook(Long id, BookRequestDto request) {
        log.info("Updating book with id: {}", id);

        bookValidator.validateBookRequest(request);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));

        // Check if ISBN is being changed and if new ISBN already exists
        if (!book.getIsbn().equals(request.isbn()) &&
                bookRepository.existsByIsbn(request.isbn())) {
            throw new InvalidBookDataException("Book with ISBN " + request.isbn() + " already exists");
        }

        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setAuthorId(request.authorId());
        book.setPublishYear(request.publishYear());

        Book updatedBook = bookRepository.save(book);
        log.info("Book updated successfully with id: {}", updatedBook.getId());

        // Publish event to Kafka
        BookEvent event = buildBookEvent(updatedBook, EventType.UPDATED);
        kafkaProducerService.publishEvent(bookEventsTopic, updatedBook.getId().toString(), event);

        return mapToResponseDto(updatedBook);
    }

    @Transactional
    public void deleteBook(Long id) {
        log.info("Deleting book with id: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));

        bookRepository.delete(book);
        log.info("Book deleted successfully with id: {}", id);

        // Publish event to Kafka
        BookEvent event = buildBookEvent(book, EventType.DELETED);
        kafkaProducerService.publishEvent(bookEventsTopic, id.toString(), event);
    }

    @Transactional(readOnly = true)
    public BookResponseDto getBookById(Long id) {
        log.info("Fetching book with id: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));

        return mapToResponseDto(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponseDto> getAllBooks() {
        log.info("Fetching all books");

        return bookRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    private BookEvent buildBookEvent(Book book, EventType eventType) {
        return BookEvent.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .isbn(book.getIsbn())
                .authorId(book.getAuthorId())
                .publishYear(book.getPublishYear())
                .eventType(eventType)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private BookResponseDto mapToResponseDto(Book book) {
        return BookResponseDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .isbn(book.getIsbn())
                .authorId(book.getAuthorId())
                .publishYear(book.getPublishYear())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }

}
