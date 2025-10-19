package com.tarkhangurbanli.author.service.impl;

import com.tarkhangurbanli.author.event.author.AuthorEvent;
import com.tarkhangurbanli.author.event.enums.EventType;
import com.tarkhangurbanli.author.exception.AuthorNotFoundException;
import com.tarkhangurbanli.author.exception.InvalidAuthorDataException;
import com.tarkhangurbanli.author.kafka.producer.KafkaProducerService;
import com.tarkhangurbanli.author.model.dto.request.AuthorRequestDto;
import com.tarkhangurbanli.author.model.dto.response.AuthorResponseDto;
import com.tarkhangurbanli.author.model.entity.Author;
import com.tarkhangurbanli.author.repository.AuthorRepository;
import com.tarkhangurbanli.author.service.AuthorService;
import com.tarkhangurbanli.author.validator.AuthorValidator;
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
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;
    private final KafkaProducerService kafkaProducerService;
    private final AuthorValidator authorValidator;

    @Value("${kafka.topics.author-events}")
    private String authorEventsTopic;

    @Transactional
    public AuthorResponseDto createAuthor(AuthorRequestDto request) {
        log.info("Creating author: {}", request);

        authorValidator.validateAuthorRequest(request);

        if (authorRepository.existsByEmail(request.email())) {
            throw new InvalidAuthorDataException("Author with email " + request.email() + " already exists");
        }

        Author author = Author.builder()
                .name(request.name())
                .email(request.email())
                .bio(request.bio())
                .build();

        Author savedAuthor = authorRepository.save(author);
        log.info("Author created successfully with id: {}", savedAuthor.getId());

        // Publish event to Kafka
        AuthorEvent event = buildAuthorEvent(savedAuthor, EventType.CREATED);
        kafkaProducerService.publishEvent(authorEventsTopic, savedAuthor.getId().toString(), event);

        return mapToResponseDto(savedAuthor);
    }

    @Transactional
    public AuthorResponseDto updateAuthor(Long id, AuthorRequestDto request) {
        log.info("Updating author with id: {}", id);

        authorValidator.validateAuthorRequest(request);

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AuthorNotFoundException("Author not found with ID: " + id));

        // Check if email is being changed and if new email already exists
        if (!author.getEmail().equals(request.email()) &&
                authorRepository.existsByEmail(request.email())) {
            throw new InvalidAuthorDataException("Author with email " + request.email() + " already exists");
        }

        author.setName(request.name());
        author.setEmail(request.email());
        author.setBio(request.bio());

        Author updatedAuthor = authorRepository.save(author);
        log.info("Author updated successfully with id: {}", updatedAuthor.getId());

        // Publish event to Kafka
        AuthorEvent event = buildAuthorEvent(updatedAuthor, EventType.UPDATED);
        kafkaProducerService.publishEvent(authorEventsTopic, updatedAuthor.getId().toString(), event);

        return mapToResponseDto(updatedAuthor);
    }

    @Transactional
    public void deleteAuthor(Long id) {
        log.info("Deleting author with id: {}", id);

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AuthorNotFoundException("Author not found with ID: " + id));

        authorRepository.delete(author);
        log.info("Author deleted successfully with id: {}", id);

        // Publish event to Kafka
        AuthorEvent event = buildAuthorEvent(author, EventType.DELETED);
        kafkaProducerService.publishEvent(authorEventsTopic, id.toString(), event);
    }

    @Transactional(readOnly = true)
    public AuthorResponseDto getAuthorById(Long id) {
        log.info("Fetching author with id: {}", id);

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new AuthorNotFoundException("Author not found with ID: " + id));

        return mapToResponseDto(author);
    }

    @Transactional(readOnly = true)
    public List<AuthorResponseDto> getAllAuthors() {
        log.info("Fetching all authors");

        return authorRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    private AuthorEvent buildAuthorEvent(Author author, EventType eventType) {
        return AuthorEvent.builder()
                .authorId(author.getId())
                .name(author.getName())
                .email(author.getEmail())
                .bio(author.getBio())
                .eventType(eventType)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private AuthorResponseDto mapToResponseDto(Author author) {
        return AuthorResponseDto.builder()
                .id(author.getId())
                .name(author.getName())
                .email(author.getEmail())
                .bio(author.getBio())
                .createdAt(author.getCreatedAt())
                .updatedAt(author.getUpdatedAt())
                .build();
    }

}
