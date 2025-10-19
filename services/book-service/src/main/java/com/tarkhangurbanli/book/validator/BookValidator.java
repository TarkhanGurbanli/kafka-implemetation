package com.tarkhangurbanli.book.validator;

import com.tarkhangurbanli.book.exception.InvalidBookDataException;
import com.tarkhangurbanli.book.model.dto.request.BookRequestDto;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
public class BookValidator {

    public void validateBookRequest(BookRequestDto request) {
        if (request == null) {
            throw new InvalidBookDataException("Book request cannot be null");
        }

        if (request.title() != null && request.title().trim().isEmpty()) {
            throw new InvalidBookDataException("Book title cannot be empty");
        }

        if (request.isbn() != null && !isValidIsbn(request.isbn())) {
            throw new InvalidBookDataException("Invalid ISBN format");
        }

        if (request.publishYear() != null && request.publishYear() > Year.now().getValue()) {
            throw new InvalidBookDataException("Publish year cannot be in the future");
        }
    }

    private boolean isValidIsbn(String isbn) {
        // Remove hyphens and spaces
        String cleanIsbn = isbn.replaceAll("[\\s-]", "");
        // Check if it's either 10 or 13 digits
        return cleanIsbn.matches("^[0-9]{10}$") || cleanIsbn.matches("^[0-9]{13}$");
    }

}
