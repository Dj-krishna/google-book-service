package com.example.demo.controller;

import com.example.demo.db.Book;
import com.example.demo.exception.BookNotFoundException;
import com.example.demo.exception.GoogleApiException;
import com.example.demo.exception.InvalidBookDataException;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import com.example.demo.service.BookService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller-layer tests for {@link BookController}.
 *
 * <p>The service layer is mocked via {@code @MockitoBean} so these tests
 * verify only the HTTP interface (request/response mapping, status codes).</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private GoogleBookService googleBookService;

    // ---------------------------------------------------------------
    //  GET /books
    // ---------------------------------------------------------------

    @Nested
    @DisplayName("GET /books")
    class GetAllBooks {

        @Test
        @DisplayName("returns all persisted books")
        void returnsAllBooks() throws Exception {
            List<Book> books = List.of(
                    new Book("id1", "Spring in Action", "Craig Walls", 500),
                    new Book("id2", "Effective Java", "Joshua Bloch", 375)
            );
            when(bookService.getAllBooks()).thenReturn(books);

            mockMvc.perform(get("/books"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value("id1"))
                    .andExpect(jsonPath("$[0].title").value("Spring in Action"))
                    .andExpect(jsonPath("$[1].id").value("id2"))
                    .andExpect(jsonPath("$[1].title").value("Effective Java"));
        }

        @Test
        @DisplayName("returns empty list when no books exist")
        void returnsEmptyList() throws Exception {
            when(bookService.getAllBooks()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/books"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    // ---------------------------------------------------------------
    //  GET /google
    // ---------------------------------------------------------------

    @Nested
    @DisplayName("GET /google")
    class SearchGoogle {

        @Test
        @DisplayName("returns upstream Google Books payload")
        void returnsGooglePayload() throws Exception {
            var item = new GoogleBook.Item("vol1", "http://self", null, null);
            var googleBook = new GoogleBook("books#volumes", 1, List.of(item));

            when(googleBookService.searchBooks("java", null, null)).thenReturn(googleBook);

            mockMvc.perform(get("/google").param("q", "java"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.kind").value("books#volumes"))
                    .andExpect(jsonPath("$.totalItems").value(1))
                    .andExpect(jsonPath("$.items[0].id").value("vol1"));
        }
    }

    // ---------------------------------------------------------------
    //  POST /books/{googleId}
    // ---------------------------------------------------------------

    @Nested
    @DisplayName("POST /books/{googleId}")
    class AddBookFromGoogle {

        @Test
        @DisplayName("happy path — returns 201 with persisted book")
        void happyPath_returns201() throws Exception {
            Book saved = new Book("ka2VUBqHiWkC", "Effective Java", "Joshua Bloch", 375);
            when(bookService.addBookFromGoogle("ka2VUBqHiWkC")).thenReturn(saved);

            mockMvc.perform(post("/books/ka2VUBqHiWkC"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value("ka2VUBqHiWkC"))
                    .andExpect(jsonPath("$.title").value("Effective Java"))
                    .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                    .andExpect(jsonPath("$.pageCount").value(375));
        }

        @Test
        @DisplayName("invalid data — returns 400 when service throws InvalidBookDataException")
        void invalidData_returns400() throws Exception {
            when(bookService.addBookFromGoogle("badId"))
                    .thenThrow(new InvalidBookDataException("volumeInfo is missing"));

            mockMvc.perform(post("/books/badId"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("not found — returns 404 when volume does not exist")
        void notFound_returns404() throws Exception {
            when(bookService.addBookFromGoogle("nonexistent"))
                    .thenThrow(new BookNotFoundException("nonexistent"));

            mockMvc.perform(post("/books/nonexistent"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("upstream error — returns 502 on Google API failure")
        void upstreamError_returns502() throws Exception {
            when(bookService.addBookFromGoogle("someId"))
                    .thenThrow(new GoogleApiException(500, "Internal Server Error"));

            mockMvc.perform(post("/books/someId"))
                    .andExpect(status().isBadGateway())
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("gateway timeout — returns 504 on upstream timeout")
        void timeout_returns504() throws Exception {
            when(bookService.addBookFromGoogle("timeoutId"))
                    .thenThrow(new GoogleApiException(504, "Gateway Timeout"));

            mockMvc.perform(post("/books/timeoutId"))
                    .andExpect(status().isGatewayTimeout())
                    .andExpect(jsonPath("$.message").exists());
        }
    }
}
