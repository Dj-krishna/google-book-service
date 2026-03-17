package com.example.demo.service;

import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import com.example.demo.exception.InvalidBookDataException;
import com.example.demo.google.GoogleBookService;
import com.example.demo.google.GoogleVolume;
import com.example.demo.mapper.BookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business-logic layer for book operations.
 *
 * <p>Orchestrates fetching volumes from the Google Books API,
 * validating the response, mapping to our local model, and
 * persisting via the repository.</p>
 */
@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final GoogleBookService googleBookService;
    private final BookMapper bookMapper;
    private final BookRepository bookRepository;

    /**
     * Creates a new {@code BookService}.
     *
     * @param googleBookService client for the Google Books API
     * @param bookMapper        MapStruct mapper (GoogleVolume → Book)
     * @param bookRepository    JPA repository for Book entities
     */
    public BookService(GoogleBookService googleBookService,
                       BookMapper bookMapper,
                       BookRepository bookRepository) {
        this.googleBookService = googleBookService;
        this.bookMapper = bookMapper;
        this.bookRepository = bookRepository;
    }

    /**
     * Returns every book currently stored in the personal list.
     *
     * @return all persisted books
     */
    public List<Book> getAllBooks() {
        log.debug("Fetching all books from the database");
        return bookRepository.findAll();
    }

    /**
     * Adds a book to the personal list by fetching its details from
     * the Google Books API.
     *
     * <ol>
     *   <li>Calls the Google Books API to retrieve the volume.</li>
     *   <li>Validates that the response contains the required fields.</li>
     *   <li>Maps the upstream model to a {@link Book} via MapStruct.</li>
     *   <li>Persists the book.</li>
     * </ol>
     *
     * @param googleId the Google Books volume ID
     * @return the newly persisted book
     * @throws com.example.demo.exception.BookNotFoundException    if the volume ID is not found upstream
     * @throws InvalidBookDataException if the upstream data is missing required fields
     * @throws com.example.demo.exception.GoogleApiException       if the upstream API returns an error
     */
    public Book addBookFromGoogle(String googleId) {
        log.info("Adding book from Google Books API, volumeId='{}'", googleId);

        // 1. Fetch from Google
        GoogleVolume volume = googleBookService.fetchVolume(googleId);

        // 2. Validate
        validateVolume(volume);

        // 3. Map
        Book book = bookMapper.toBook(volume);
        log.debug("Mapped volume to book: id='{}', title='{}', author='{}', pageCount={}",
                book.getId(), book.getTitle(), book.getAuthor(), book.getPageCount());

        // 4. Persist
        Book saved = bookRepository.save(book);
        log.info("Persisted book: id='{}'", saved.getId());

        return saved;
    }

    /**
     * Validates that a fetched volume contains the minimum required data.
     *
     * @param volume the volume to validate
     * @throws InvalidBookDataException if volumeInfo or title is missing
     */
    private void validateVolume(GoogleVolume volume) {
        if (volume.volumeInfo() == null) {
            throw new InvalidBookDataException("volumeInfo is missing");
        }
        String title = volume.volumeInfo().title();
        if (title == null || title.isBlank()) {
            throw new InvalidBookDataException("title is missing or blank");
        }
    }
}
