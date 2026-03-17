package com.example.demo.google;

/**
 * Represents a single volume returned by the Google Books API
 * endpoint {@code GET /volumes/{id}}.
 *
 * <p>Reuses {@link GoogleBook.VolumeInfo} to avoid duplicating
 * the nested structure already defined for search results.</p>
 *
 * @param id         Google volume identifier
 * @param selfLink   API self-link for this volume
 * @param volumeInfo detailed metadata (title, authors, page count, etc.)
 */
public record GoogleVolume(
        String id,
        String selfLink,
        GoogleBook.VolumeInfo volumeInfo
) {}
