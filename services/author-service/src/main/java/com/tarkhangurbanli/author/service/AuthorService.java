package com.tarkhangurbanli.author.service;

import com.tarkhangurbanli.author.model.dto.request.AuthorRequestDto;
import com.tarkhangurbanli.author.model.dto.response.AuthorResponseDto;

import java.util.List;

public interface AuthorService {
    AuthorResponseDto createAuthor(AuthorRequestDto request);

    AuthorResponseDto updateAuthor(Long id, AuthorRequestDto request);

    void deleteAuthor(Long id);

    AuthorResponseDto getAuthorById(Long id);

    List<AuthorResponseDto> getAllAuthors();
}
