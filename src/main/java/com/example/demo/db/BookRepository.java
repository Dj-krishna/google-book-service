package com.example.demo.db;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link Book} entities.
 * Uses the Google volume ID (String) as the primary key.
 */
public interface BookRepository extends JpaRepository<Book, String> {
}
