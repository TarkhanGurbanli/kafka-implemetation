package com.tarkhangurbanli.author.repository;

import com.tarkhangurbanli.author.model.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByEmail(String email);

    boolean existsByEmail(String email);
}
