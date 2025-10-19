package com.tarkhangurbanli.author.validator;

import com.tarkhangurbanli.author.exception.InvalidAuthorDataException;
import com.tarkhangurbanli.author.model.dto.request.AuthorRequestDto;
import org.springframework.stereotype.Component;

@Component
public class AuthorValidator {

    public void validateAuthorRequest(AuthorRequestDto request) {
        if (request == null) {
            throw new InvalidAuthorDataException("Author request cannot be null");
        }

        if (request.name() != null && request.name().trim().isEmpty()) {
            throw new InvalidAuthorDataException("Author name cannot be empty");
        }

        if (request.email() != null && !isValidEmail(request.email())) {
            throw new InvalidAuthorDataException("Invalid email format");
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(emailRegex);
    }
}