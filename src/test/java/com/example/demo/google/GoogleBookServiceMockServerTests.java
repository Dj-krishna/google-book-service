package com.example.demo.google;

import com.example.demo.exception.BookNotFoundException;
import com.example.demo.exception.GoogleApiException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for {@link GoogleBookService} using MockWebServer.
 *
 * <p>Covers search, fetchVolume, error handling for various HTTP
 * status codes, and API key verification.</p>
 */
@SpringBootTest
class GoogleBookServiceMockServerTests {

    static MockWebServer server;

    @BeforeAll
    static void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterAll
    static void stopServer() throws IOException {
        server.shutdown();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("google.books.base-url", () -> server.url("/").toString());
        registry.add("google.books.api-key", () -> "test-api-key");
    }

    @Autowired
    private GoogleBookService googleBookService;

    // ---------------------------------------------------------------
    //  searchBooks
    // ---------------------------------------------------------------

    @Test
    @DisplayName("searchBooks — returns parsed search results")
    void search_mocked_returnsEffectiveJava() throws Exception {
        String body = Files.readString(Paths.get("src", "test", "resources", "effectivejava.json"));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody(body));

        GoogleBook result = googleBookService.searchBooks("effective+java", 5, 0);

        assertThat(result).isNotNull();
        assertThat(result.kind()).isEqualTo("books#volumes");
        assertThat(result.items()).isNotEmpty();
        assertThat(result.items().get(0).volumeInfo().title()).isEqualTo("Effective Java");
    }

    // ---------------------------------------------------------------
    //  fetchVolume — happy path
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — returns a valid GoogleVolume")
    void fetchVolume_happyPath() throws Exception {
        String body = Files.readString(Paths.get("src", "test", "resources", "single_volume.json"));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody(body));

        GoogleVolume volume = googleBookService.fetchVolume("ka2VUBqHiWkC");

        assertThat(volume).isNotNull();
        assertThat(volume.id()).isEqualTo("ka2VUBqHiWkC");
        assertThat(volume.volumeInfo().title()).isEqualTo("Effective Java");
        assertThat(volume.volumeInfo().authors()).contains("Joshua Bloch");
        assertThat(volume.volumeInfo().pageCount()).isEqualTo(375);
    }

    // ---------------------------------------------------------------
    //  fetchVolume — 404 Not Found
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws BookNotFoundException on 404")
    void fetchVolume_404_throwsBookNotFound() {
        server.enqueue(new MockResponse()
                .setResponseCode(404)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"error\":{\"code\":404,\"message\":\"Not found\"}}"));

        assertThatThrownBy(() -> googleBookService.fetchVolume("nonexistent"))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("nonexistent");
    }

    // ---------------------------------------------------------------
    //  fetchVolume — 500 Internal Server Error
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws GoogleApiException on 500")
    void fetchVolume_500_throwsGoogleApiException() {
        server.enqueue(new MockResponse()
                .setResponseCode(500)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"error\":{\"code\":500,\"message\":\"Server error\"}}"));

        assertThatThrownBy(() -> googleBookService.fetchVolume("servErr"))
                .isInstanceOf(GoogleApiException.class)
                .satisfies(ex -> assertThat(((GoogleApiException) ex).getStatusCode()).isEqualTo(500));
    }

    // ---------------------------------------------------------------
    //  fetchVolume — 502 Bad Gateway
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws GoogleApiException on 502")
    void fetchVolume_502_throwsGoogleApiException() {
        server.enqueue(new MockResponse().setResponseCode(502));

        assertThatThrownBy(() -> googleBookService.fetchVolume("bg502"))
                .isInstanceOf(GoogleApiException.class)
                .satisfies(ex -> assertThat(((GoogleApiException) ex).getStatusCode()).isEqualTo(502));
    }

    // ---------------------------------------------------------------
    //  fetchVolume — 503 Service Unavailable
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws GoogleApiException on 503")
    void fetchVolume_503_throwsGoogleApiException() {
        server.enqueue(new MockResponse().setResponseCode(503));

        assertThatThrownBy(() -> googleBookService.fetchVolume("su503"))
                .isInstanceOf(GoogleApiException.class)
                .satisfies(ex -> assertThat(((GoogleApiException) ex).getStatusCode()).isEqualTo(503));
    }

    // ---------------------------------------------------------------
    //  fetchVolume — 504 Gateway Timeout
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws GoogleApiException on 504")
    void fetchVolume_504_throwsGoogleApiException() {
        server.enqueue(new MockResponse().setResponseCode(504));

        assertThatThrownBy(() -> googleBookService.fetchVolume("gt504"))
                .isInstanceOf(GoogleApiException.class)
                .satisfies(ex -> assertThat(((GoogleApiException) ex).getStatusCode()).isEqualTo(504));
    }

    // ---------------------------------------------------------------
    //  API key verification
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — includes API key in the request URL")
    void fetchVolume_includesApiKey() throws Exception {
        String body = Files.readString(Paths.get("src", "test", "resources", "single_volume.json"));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody(body));

        googleBookService.fetchVolume("ka2VUBqHiWkC");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).contains("key=test-api-key");
    }

    @Test
    @DisplayName("searchBooks — includes API key in the request URL")
    void searchBooks_includesApiKey() throws Exception {
        String body = Files.readString(Paths.get("src", "test", "resources", "effectivejava.json"));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody(body));

        googleBookService.searchBooks("java", 5, 0);

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).contains("key=test-api-key");
    }

    // ---------------------------------------------------------------
    //  API key — 401 Unauthorized
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws GoogleApiException on 401 (bad API key)")
    void fetchVolume_401_throwsGoogleApiException() {
        server.enqueue(new MockResponse()
                .setResponseCode(401)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"error\":{\"code\":401,\"message\":\"Unauthorized\"}}"));

        assertThatThrownBy(() -> googleBookService.fetchVolume("authFail"))
                .isInstanceOf(GoogleApiException.class)
                .satisfies(ex -> assertThat(((GoogleApiException) ex).getStatusCode()).isEqualTo(401));
    }

    // ---------------------------------------------------------------
    //  API key — 403 Forbidden
    // ---------------------------------------------------------------

    @Test
    @DisplayName("fetchVolume — throws GoogleApiException on 403 (forbidden)")
    void fetchVolume_403_throwsGoogleApiException() {
        server.enqueue(new MockResponse()
                .setResponseCode(403)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"error\":{\"code\":403,\"message\":\"Forbidden\"}}"));

        assertThatThrownBy(() -> googleBookService.fetchVolume("forbidden"))
                .isInstanceOf(GoogleApiException.class)
                .satisfies(ex -> assertThat(((GoogleApiException) ex).getStatusCode()).isEqualTo(403));
    }
}
