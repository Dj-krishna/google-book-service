package com.example.demo.service;

import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import com.example.demo.exception.InvalidBookDataException;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import com.example.demo.google.GoogleVolume;
import com.example.demo.mapper.BookMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link BookService}.
 *
 * <p>All dependencies are mocked via Mockito so these tests focus
 * exclusively on the business logic (validation, orchestration).</p>
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTests {

    @Mock
    private GoogleBookService googleBookService;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    // ---------------------------------------------------------------
    //  getAllBooks
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getAllBooks delegates to the repository")
    void getAllBooks_delegatesToRepo() {
        List<Book> expected = List.of(new Book("1", "Title", "Author"));
        when(bookRepository.findAll()).thenReturn(expected);

        List<Book> result = bookService.getAllBooks();

        assertThat(result).isEqualTo(expected);
        verify(bookRepository).findAll();
    }

    // ---------------------------------------------------------------
    //  addBookFromGoogle – happy path
    // ---------------------------------------------------------------

    @Test
    @DisplayName("addBookFromGoogle — happy path persists and returns the book")
    void addBookFromGoogle_happyPath() {
        GoogleBook.VolumeInfo info = new GoogleBook.VolumeInfo(
                "Effective Java", List.of("Joshua Bloch"), "2008-05-08",
                "Addison-Wesley", 375, "BOOK", "NOT_MATURE",
                List.of("Computers"), "en", null, null);
        GoogleVolume volume = new GoogleVolume("ka2VUBqHiWkC", "http://self", info);
        Book mapped = new Book("ka2VUBqHiWkC", "Effective Java", "Joshua Bloch", 375);

        when(googleBookService.fetchVolume("ka2VUBqHiWkC")).thenReturn(volume);
        when(bookMapper.toBook(volume)).thenReturn(mapped);
        when(bookRepository.save(mapped)).thenReturn(mapped);

        Book result = bookService.addBookFromGoogle("ka2VUBqHiWkC");

        assertThat(result.getId()).isEqualTo("ka2VUBqHiWkC");
        assertThat(result.getTitle()).isEqualTo("Effective Java");
        assertThat(result.getAuthor()).isEqualTo("Joshua Bloch");
        assertThat(result.getPageCount()).isEqualTo(375);

        verify(googleBookService).fetchVolume("ka2VUBqHiWkC");
        verify(bookMapper).toBook(volume);
        verify(bookRepository).save(mapped);
    }

    // ---------------------------------------------------------------
    //  addBookFromGoogle – validation failure: missing volumeInfo
    // ---------------------------------------------------------------

    @Test
    @DisplayName("addBookFromGoogle — throws when volumeInfo is null")
    void addBookFromGoogle_missingVolumeInfo_throws() {
        GoogleVolume volume = new GoogleVolume("badId", "http://self", null);
        when(googleBookService.fetchVolume("badId")).thenReturn(volume);

        assertThatThrownBy(() -> bookService.addBookFromGoogle("badId"))
                .isInstanceOf(InvalidBookDataException.class)
                .hasMessageContaining("volumeInfo is missing");

        verify(bookRepository, never()).save(any());
    }

    // ---------------------------------------------------------------
    //  addBookFromGoogle – validation failure: blank title
    // ---------------------------------------------------------------

    @Test
    @DisplayName("addBookFromGoogle — throws when title is blank")
    void addBookFromGoogle_blankTitle_throws() {
        GoogleBook.VolumeInfo info = new GoogleBook.VolumeInfo(
                "  ", null, null, null, null, null, null, null, null, null, null);
        GoogleVolume volume = new GoogleVolume("blankTitle", "http://self", info);
        when(googleBookService.fetchVolume("blankTitle")).thenReturn(volume);

        assertThatThrownBy(() -> bookService.addBookFromGoogle("blankTitle"))
                .isInstanceOf(InvalidBookDataException.class)
                .hasMessageContaining("title is missing or blank");

        verify(bookRepository, never()).save(any());
    }

    // ---------------------------------------------------------------
    //  addBookFromGoogle – validation failure: null title
    // ---------------------------------------------------------------

    @Test
    @DisplayName("addBookFromGoogle — throws when title is null")
    void addBookFromGoogle_nullTitle_throws() {
        GoogleBook.VolumeInfo info = new GoogleBook.VolumeInfo(
                null, List.of("Author"), null, null, 100, null, null, null, null, null, null);
        GoogleVolume volume = new GoogleVolume("nullTitle", "http://self", info);
        when(googleBookService.fetchVolume("nullTitle")).thenReturn(volume);

        assertThatThrownBy(() -> bookService.addBookFromGoogle("nullTitle"))
                .isInstanceOf(InvalidBookDataException.class)
                .hasMessageContaining("title is missing or blank");

        verify(bookRepository, never()).save(any());
    }
}
