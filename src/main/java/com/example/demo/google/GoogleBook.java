package com.example.demo.google;

import java.util.List;

/**
 * Represents the response from the Google Books API search endpoint
 * {@code GET /volumes?q=...}.
 *
 * @param kind       resource type (e.g. "books#volumes")
 * @param totalItems total number of matching results
 * @param items      list of matching volumes
 */
public record GoogleBook(
        String kind,
        int totalItems,
        List<Item> items
) {

    /**
     * A single volume item within a search result.
     */
    public record Item(
            String id,
            String selfLink,
            VolumeInfo volumeInfo,
            SearchInfo searchInfo
    ) {}

    /**
     * Free-text search snippet for a volume.
     */
    public record SearchInfo(
            String textSnippet
    ) {}

    /**
     * Core metadata about a volume (title, authors, pages, etc.).
     */
    public record VolumeInfo(
            String title,
            List<String> authors,
            String publishedDate,
            String publisher,
            Integer pageCount,
            String printType,
            String maturityRating,
            List<String> categories,
            String language,
            String previewLink,
            String infoLink
    ) {}
}

