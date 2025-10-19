package com.tarkhangurbanli.book.service;

import com.tarkhangurbanli.book.model.dto.request.BookRequestDto;
import com.tarkhangurbanli.book.model.dto.response.BookResponseDto;

import java.util.List;

public interface BookService {
    BookResponseDto createBook(BookRequestDto request);

    BookResponseDto updateBook(Long id, BookRequestDto request);

    void deleteBook(Long id);

    BookResponseDto getBookById(Long id);

    List<BookResponseDto> getAllBooks();
}
