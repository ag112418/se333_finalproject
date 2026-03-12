package com.se333.library.service;

import com.se333.library.exception.BookNotFoundException;
import com.se333.library.model.Book;
import com.se333.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository);
    }

    @Test
    void getBookByIdThrowsWhenMissing() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void getBookByIdReturnsWhenPresent() {
        Book book = new Book("T", "A", "I", 2000);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        assertEquals(book, bookService.getBookById(1L));
    }

    @Test
    void getBookByIsbnThrowsWhenMissing() {
        when(bookRepository.findByIsbn("x")).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.getBookByIsbn("x"));
    }

    @Test
    void getBookByIsbnReturnsWhenPresent() {
        Book book = new Book("T", "A", "I", 2000);
        when(bookRepository.findByIsbn("I")).thenReturn(Optional.of(book));
        assertEquals(book, bookService.getBookByIsbn("I"));
    }

    @Test
    void addBookThrowsOnDuplicateIsbn() {
        Book book = new Book("T", "A", "ISBN", 2000);
        when(bookRepository.existsByIsbn("ISBN")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookService.addBook(book));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    void addBookSavesWhenUnique() {
        Book book = new Book("T", "A", "ISBN", 2000);
        when(bookRepository.existsByIsbn("ISBN")).thenReturn(false);
        when(bookRepository.save(book)).thenReturn(book);
        assertEquals(book, bookService.addBook(book));
    }

    @Test
    void updateBookCopiesEditableFields() {
        Book existing = new Book("Old", "Old A", "X", 1990);
        Book incoming = new Book("New", "New A", "X", 2001);

        when(bookRepository.findById(9L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.updateBook(9L, incoming);

        assertEquals("New", result.getTitle());
        assertEquals("New A", result.getAuthor());
        assertEquals(2001, result.getYear());
    }

    @Test
    void deleteBookThrowsWhenOnLoan() {
        Book onLoan = new Book("B", "A", "I", 2020);
        onLoan.setAvailable(false);
        when(bookRepository.findById(3L)).thenReturn(Optional.of(onLoan));

        assertThrows(IllegalStateException.class, () -> bookService.deleteBook(3L));
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void deleteBookDeletesWhenAvailable() {
        Book available = new Book("B", "A", "I", 2020);
        available.setAvailable(true);
        when(bookRepository.findById(3L)).thenReturn(Optional.of(available));

        bookService.deleteBook(3L);

        verify(bookRepository).delete(available);
    }

    @Test
    void searchByAuthorValidatesInput() {
        assertThrows(IllegalArgumentException.class, () -> bookService.searchByAuthor(" "));
    }

    @Test
    void searchByAuthorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> bookService.searchByAuthor(null));
    }

    @Test
    void searchByAuthorReturnsRepositoryResults() {
        when(bookRepository.findByAuthorContainingIgnoreCase("Rowling")).thenReturn(List.of());
        assertEquals(0, bookService.searchByAuthor("Rowling").size());
    }

    @Test
    void searchByTitleValidatesInput() {
        assertThrows(IllegalArgumentException.class, () -> bookService.searchByTitle(null));
    }

    @Test
    void searchByTitleRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> bookService.searchByTitle("   "));
    }

    @Test
    void searchByTitleReturnsRepositoryResults() {
        when(bookRepository.findByTitleContainingIgnoreCase("Potter")).thenReturn(List.of());
        assertEquals(0, bookService.searchByTitle("Potter").size());
    }

    @Test
    void calculateLateFeeRejectsNegativeDays() {
        assertThrows(IllegalArgumentException.class, () -> bookService.calculateLateFee(1L, -1));
    }

    @Test
    void calculateLateFeeHonors1900Boundary() {
        Book boundary = new Book("B", "A", "I", 1900);
        when(bookRepository.findById(5L)).thenReturn(Optional.of(boundary));

        double fee = bookService.calculateLateFee(5L, 4);

        assertEquals(1.0, fee);
    }

    @Test
    void calculateLateFeeUsesRareRateBefore1900() {
        Book rare = new Book("B", "A", "I", 1890);
        when(bookRepository.findById(6L)).thenReturn(Optional.of(rare));

        double fee = bookService.calculateLateFee(6L, 4);

        assertEquals(2.0, fee);
    }

    @Test
    void calculateLateFeeForZeroDaysIsZero() {
        assertEquals(0.0, bookService.calculateLateFee(99L, 0));
        verify(bookRepository, never()).findById(any());
    }

    @Test
    void getAvailableBooksDelegatesToRepository() {
        when(bookRepository.findByAvailable(true)).thenReturn(List.of());
        assertEquals(0, bookService.getAvailableBooks().size());
    }

    @Test
    void getAllBooksDelegatesToRepository() {
        when(bookRepository.findAll()).thenReturn(List.of());
        assertEquals(0, bookService.getAllBooks().size());
    }
}