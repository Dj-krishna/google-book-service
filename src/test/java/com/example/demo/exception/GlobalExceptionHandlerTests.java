package com.example.demo.exception;

import com.example.demo.dto.ErrorResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link GlobalExceptionHandler}.
 *
 * <p>Verifies that each exception type is mapped to the correct
 * HTTP status code and produces a well-formed {@link ErrorResponse}.</p>
 */
class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("BookNotFoundException → 404")
    void bookNotFound_returns404() {
        var ex = new BookNotFoundException("abc123");
        var response = handler.handleBookNotFound(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message()).contains("abc123");
    }

    @Test
    @DisplayName("InvalidBookDataException → 400")
    void invalidBookData_returns400() {
        var ex = new InvalidBookDataException("title is missing");
        var response = handler.handleInvalidBookData(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().message()).contains("title is missing");
    }

    @Test
    @DisplayName("GoogleApiException(500) → 502 Bad Gateway")
    void googleApi500_returns502() {
        var ex = new GoogleApiException(500, "Internal Server Error");
        var response = handler.handleGoogleApiError(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(502);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(502);
    }

    @Test
    @DisplayName("GoogleApiException(504) → 504 Gateway Timeout")
    void googleApi504_returns504() {
        var ex = new GoogleApiException(504, "Gateway Timeout");
        var response = handler.handleGoogleApiError(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(504);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(504);
    }

    @Test
    @DisplayName("GoogleApiException(401) → 502 Bad Gateway (upstream auth failure)")
    void googleApi401_returns502() {
        var ex = new GoogleApiException(401, "Unauthorized");
        var response = handler.handleGoogleApiError(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(502);
    }

    @Test
    @DisplayName("GoogleApiException(403) → 502 Bad Gateway (upstream auth failure)")
    void googleApi403_returns502() {
        var ex = new GoogleApiException(403, "Forbidden");
        var response = handler.handleGoogleApiError(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(502);
    }

    @Test
    @DisplayName("Generic exception → 500")
    void genericException_returns500() {
        var ex = new RuntimeException("something broke");
        var response = handler.handleGenericException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
        assertThat(response.getBody().message()).contains("something broke");
    }
}
