package com.example.demo.db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA entity representing a book in the personal reading list.
 *
 * <p>The primary key ({@link #id}) is the Google Books volume
 * identifier, which links this record back to the upstream API.</p>
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    /** Google Books API volume identifier (used as primary key). */
    @Id
    private String id;

    /** Title of the book. */
    private String title;

    /** First author of the book (or "Unknown" if none). */
    private String author;

    /** Total page count, may be {@code null} if not provided by Google. */
    private Integer pageCount;

    /**
     * Convenience constructor for creating a book without page count.
     *
     * @param id     Google volume ID
     * @param title  book title
     * @param author book author
     */
    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }
}

