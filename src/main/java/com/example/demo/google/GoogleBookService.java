package com.example.demo.google;

import com.example.demo.exception.BookNotFoundException;
import com.example.demo.exception.GoogleApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Service responsible for all communication with the Google Books API.
 *
 * <p>Uses Spring's {@link RestClient} with a configurable base URL and
 * an optional API key that is appended to every request.</p>
 *
 * <h3>Assumptions</h3>
 * <ul>
 *   <li>The API key is supplied via the {@code google.books.api-key}
 *       property (typically injected from the {@code GOOGLE_BOOKS_API_KEY}
 *       environment variable).</li>
 *   <li>An empty or blank key is allowed for local development; the
 *       {@code key} query parameter is simply omitted in that case.</li>
 * </ul>
 */
@Service
public class GoogleBookService {

    private static final Logger log = LoggerFactory.getLogger(GoogleBookService.class);

    private final RestClient restClient;
    private final String apiKey;

    /**
     * Creates a new {@code GoogleBookService}.
     *
     * @param baseUrl base URL for the Google Books API
     * @param apiKey  Google API key (may be blank for keyless access)
     */
    public GoogleBookService(
            @Value("${google.books.base-url:https://www.googleapis.com/books/v1}") String baseUrl,
            @Value("${google.books.api-key:}") String apiKey) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    /**
     * Searches for books matching the given query string.
     *
     * @param query      search terms (e.g. "effective+java")
     * @param maxResults maximum number of results (default 10)
     * @param startIndex pagination offset (default 0)
     * @return the upstream Google Books search response
     */
    public GoogleBook searchBooks(String query, Integer maxResults, Integer startIndex) {
        log.info("Searching Google Books API for query='{}', maxResults={}, startIndex={}",
                query, maxResults, startIndex);

        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/volumes")
                                .queryParam("q", query)
                                .queryParam("maxResults", maxResults != null ? maxResults : 10)
                                .queryParam("startIndex", startIndex != null ? startIndex : 0);
                        if (apiKey != null && !apiKey.isBlank()) {
                            uriBuilder.queryParam("key", apiKey);
                        }
                        return uriBuilder.build();
                    })
                    .retrieve()
                    .body(GoogleBook.class);
        } catch (RestClientResponseException ex) {
            log.error("Google API search failed with status {}: {}", ex.getStatusCode(), ex.getMessage());
            throw new GoogleApiException(ex.getStatusCode().value(),
                    "Google Books search failed: " + ex.getMessage());
        }
    }

    /**
     * Fetches a single volume by its Google Books volume ID.
     *
     * @param volumeId the unique Google volume identifier
     * @return the volume details
     * @throws BookNotFoundException  if the API returns 404
     * @throws GoogleApiException     if the API returns a server or auth error
     */
    public GoogleVolume fetchVolume(String volumeId) {
        log.info("Fetching volume details from Google Books API for id='{}'", volumeId);

        try {
            GoogleVolume volume = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/volumes/{id}");
                        if (apiKey != null && !apiKey.isBlank()) {
                            uriBuilder.queryParam("key", apiKey);
                        }
                        return uriBuilder.build(volumeId);
                    })
                    .retrieve()
                    .body(GoogleVolume.class);

            if (volume == null) {
                throw new BookNotFoundException(volumeId);
            }

            log.debug("Successfully fetched volume: id='{}', title='{}'",
                    volume.id(),
                    volume.volumeInfo() != null ? volume.volumeInfo().title() : "N/A");

            return volume;
        } catch (RestClientResponseException ex) {
            HttpStatusCode status = ex.getStatusCode();
            log.error("Google API fetchVolume failed with status {}: {}", status, ex.getMessage());

            if (status.value() == 404) {
                throw new BookNotFoundException(volumeId);
            }
            throw new GoogleApiException(status.value(),
                    "Google Books API error (HTTP " + status.value() + "): " + ex.getMessage());
        }
    }
}
