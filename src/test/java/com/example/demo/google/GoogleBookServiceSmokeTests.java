package com.example.demo.google;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

/**
 * Smoke test that calls the <strong>real</strong> Google Books API.
 *
 * <p>Intended for CI smoke runs. Requires network access and a valid
 * {@code GOOGLE_BOOKS_API_KEY}. The tests are automatically skipped
 * if the key is not set.</p>
 */
@SpringBootTest
class GoogleBookServiceSmokeTests {

    @Autowired
    private GoogleBookService googleBookService;

    @Autowired
    private Environment env;

    @Test
    @DisplayName("searchBooks — real API returns Effective Java")
    void search_effectiveJava_returnsStructuredResults() {
        assumeApiKeyPresent();

        GoogleBook result = googleBookService.searchBooks("effective+java", 5, 0);
        assertThat(result).isNotNull();
        assertThat(result.kind()).isEqualTo("books#volumes");
        assertThat(result.totalItems()).isGreaterThan(0);
        assertThat(result.items()).isNotNull().isNotEmpty();

        GoogleBook.Item first = result.items().get(0);
        assertThat(first.id()).isNotBlank();
        assertThat(first.volumeInfo()).isNotNull();
        assertThat(first.volumeInfo().title()).isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("fetchVolume — real API returns volume details")
    void fetchVolume_realApi_returnsVolume() {
        assumeApiKeyPresent();

        GoogleVolume volume = googleBookService.fetchVolume("ka2VUBqHiWkC");
        assertThat(volume).isNotNull();
        assertThat(volume.id()).isEqualTo("ka2VUBqHiWkC");
        assertThat(volume.volumeInfo()).isNotNull();
        assertThat(volume.volumeInfo().title()).isEqualTo("Effective Java");
        assertThat(volume.volumeInfo().authors()).contains("Joshua Bloch");
    }

    private void assumeApiKeyPresent() {
        String apiKey = env.getProperty("google.books.api-key", "");
        assumeThat(apiKey)
                .as("Skipping smoke test: GOOGLE_BOOKS_API_KEY is not set")
                .isNotBlank();
    }
}
