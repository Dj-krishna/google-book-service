package com.example.demo.mapper;

import com.example.demo.db.Book;
import com.example.demo.google.GoogleVolume;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

/**
 * MapStruct mapper that converts a {@link GoogleVolume} (upstream API
 * response) into a local {@link Book} entity.
 *
 * <p>Custom mappings:</p>
 * <ul>
 *   <li>{@code volume.id} → {@code book.id}</li>
 *   <li>{@code volume.volumeInfo.title} → {@code book.title}</li>
 *   <li>{@code volume.volumeInfo.authors[0]} → {@code book.author}</li>
 *   <li>{@code volume.volumeInfo.pageCount} → {@code book.pageCount}</li>
 * </ul>
 */
@Mapper(componentModel = "spring")
public interface BookMapper {

    /**
     * Maps a Google Books volume to a persisted Book entity.
     *
     * @param volume the upstream volume response
     * @return a Book ready for persistence
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "volumeInfo.title", target = "title")
    @Mapping(source = "volumeInfo.authors", target = "author", qualifiedByName = "firstAuthor")
    @Mapping(source = "volumeInfo.pageCount", target = "pageCount")
    Book toBook(GoogleVolume volume);

    /**
     * Extracts the first author from the authors list, or returns
     * {@code "Unknown"} if the list is null or empty.
     */
    @Named("firstAuthor")
    default String firstAuthor(List<String> authors) {
        if (authors == null || authors.isEmpty()) {
            return "Unknown";
        }
        return authors.get(0);
    }
}
