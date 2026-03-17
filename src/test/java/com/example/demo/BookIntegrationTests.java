package com.example.demo;

import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assumptions.assumeThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full integration test that hits the <strong>real</strong> Google Books API
 * and writes to the real (H2) database.
 *
 * <p>This test requires a valid {@code GOOGLE_BOOKS_API_KEY} environment variable.
 * If the key is missing or blank the test is skipped automatically.</p>
 *
 * <h3>Assumptions</h3>
 * <ul>
 *   <li>The Google Books API is reachable.</li>
 *   <li>The volume {@code ka2VUBqHiWkC} ("Effective Java") exists.</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private Environment env;

    @BeforeEach
    void cleanDb() {
        bookRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /books/{googleId} — real API call persists book to DB")
    void addBookFromGoogle_realApi_persistsBook() throws Exception {
        assumeApiKeyPresent();

        // "Effective Java" by Joshua Bloch
        String googleId = "ka2VUBqHiWkC";

        mockMvc.perform(post("/books/" + googleId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(googleId))
                .andExpect(jsonPath("$.title").isNotEmpty())
                .andExpect(jsonPath("$.author").isNotEmpty());

        // Verify it really got persisted
        assertThat(bookRepository.findById(googleId)).isPresent();
    }

    @Test
    @DisplayName("POST /books/{googleId} — nonexistent volume returns error")
    void addBookFromGoogle_realApi_nonexistent() throws Exception {
        assumeApiKeyPresent();

        mockMvc.perform(post("/books/totallyFakeIdThatDoesNotExist12345"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertThat(status).as("Expected a 4xx or 5xx status").isBetween(400, 599);
                });

        // Nothing should be persisted
        assertThat(bookRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("GET /books — returns all previously persisted books")
    void getAllBooks_realDb() throws Exception {
        bookRepository.save(new Book("test1", "Test Book One", "Author A", 100));
        bookRepository.save(new Book("test2", "Test Book Two", "Author B", 200));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[1].id").exists());
    }

    private void assumeApiKeyPresent() {
        String apiKey = env.getProperty("google.books.api-key", "");
        assumeThat(apiKey)
                .as("Skipping integration test: GOOGLE_BOOKS_API_KEY is not set")
                .isNotBlank();
    }
}
