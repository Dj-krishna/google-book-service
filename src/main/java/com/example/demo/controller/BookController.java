package com.example.demo.controller;

import com.example.demo.db.Book;
import com.example.demo.dto.ErrorResponse;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import com.example.demo.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing endpoints for the personal book list
 * and Google Books API integration.
 *
 * <p>
 * This controller is intentionally <em>thin</em> — all business logic
 * lives in {@link BookService} and {@link GoogleBookService}.
 * </p>
 */
@RestController
@Tag(name = "Books", description = "Personal book list and Google Books integration")
public class BookController {

    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    private final BookService bookService;
    private final GoogleBookService googleBookService;

    public BookController(BookService bookService, GoogleBookService googleBookService) {
        this.bookService = bookService;
        this.googleBookService = googleBookService;
    }

    /**
     * Returns all books currently in the personal list.
     *
     * @return list of all persisted books
     */
    @Operation(summary = "List all books", description = "Returns every book in the personal reading list")
    @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    @GetMapping("/books")
    public List<Book> getAllBooks() {
        log.info("GET /books");
        return bookService.getAllBooks();
    }

    /**
     * Searches the Google Books API and returns the upstream response as-is.
     *
     * @param query      search terms
     * @param maxResults optional maximum number of results
     * @param startIndex optional pagination offset
     * @return the raw Google Books search response
     */
    @Operation(summary = "Search Google Books", description = "Proxies a search to the Google Books API and returns the raw response")
    @ApiResponse(responseCode = "200", description = "Search results returned")
    @ApiResponse(responseCode = "502", description = "Google API error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/google")
    public GoogleBook searchGoogleBooks(
            @Parameter(description = "Search query", example = "effective java") @RequestParam("q") String query,
            @Parameter(description = "Max results to return") @RequestParam(value = "maxResults", required = false) Integer maxResults,
            @Parameter(description = "Pagination offset") @RequestParam(value = "startIndex", required = false) Integer startIndex) {
        log.info("GET /google?q={}", query);
        return googleBookService.searchBooks(query, maxResults, startIndex);
    }

    /**
     * Adds a book to the personal list by looking it up via the
     * Google Books API volume ID.
     *
     * @param googleId Google Books volume ID (path variable)
     * @return the newly persisted book with HTTP 201
     */
    @Operation(summary = "Add book from Google", description = "Fetches a book by Google volume ID and saves it to the personal list")
    @ApiResponse(responseCode = "201", description = "Book added successfully")
    @ApiResponse(responseCode = "400", description = "Invalid book data from Google", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Volume not found on Google Books", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "502", description = "Google API error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/books/{googleId}")
    public ResponseEntity<Book> addBookFromGoogle(
            @Parameter(description = "Google Books volume ID", example = "ka2VUBqHiWkC") @PathVariable String googleId) {
        log.info("POST /books/{}", googleId);
        Book saved = bookService.addBookFromGoogle(googleId);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
