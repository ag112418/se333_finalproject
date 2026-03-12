package com.se333.library.controller;

import com.se333.library.model.Book;
import com.se333.library.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookControllerTest {

    private BookService bookService;
    private BookController controller;

    @BeforeEach
    void setUp() {
        bookService = mock(BookService.class);
        controller = new BookController(bookService);
    }

    @Test
    void addBookReturnsCreated() {
        Book b = new Book("T", "A", "I", 2000);
        when(bookService.addBook(b)).thenReturn(b);

        var response = controller.addBook(b);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(b, response.getBody());
    }

    @Test
    void getAllBooksReturnsOk() {
        when(bookService.getAllBooks()).thenReturn(List.of(new Book("T", "A", "I", 2000)));
        assertEquals(200, controller.getAllBooks().getStatusCode().value());
    }

    @Test
    void getBookByIdReturnsBody() {
        Book b = new Book("T", "A", "I", 2000);
        when(bookService.getBookById(1L)).thenReturn(b);
        assertEquals(b, controller.getBookById(1L).getBody());
    }

    @Test
    void getBookByIsbnReturnsBody() {
        Book b = new Book("T", "A", "I", 2000);
        when(bookService.getBookByIsbn("I")).thenReturn(b);
        assertEquals(b, controller.getBookByIsbn("I").getBody());
    }

    @Test
    void updateBookReturnsOk() {
        Book b = new Book("T", "A", "I", 2000);
        when(bookService.updateBook(1L, b)).thenReturn(b);
        assertEquals(200, controller.updateBook(1L, b).getStatusCode().value());
    }

    @Test
    void searchEndpointsReturnOk() {
        when(bookService.searchByAuthor("A")).thenReturn(List.of());
        when(bookService.searchByTitle("T")).thenReturn(List.of());
        when(bookService.getAvailableBooks()).thenReturn(List.of());

        assertEquals(200, controller.searchByAuthor("A").getStatusCode().value());
        assertEquals(200, controller.searchByTitle("T").getStatusCode().value());
        assertEquals(200, controller.getAvailableBooks().getStatusCode().value());
    }

    @Test
    void calculateLateFeeReturnsOk() {
        when(bookService.calculateLateFee(3L, 2)).thenReturn(0.5);
        assertEquals(0.5, controller.calculateLateFee(3L, 2).getBody());
    }

    @Test
    void deleteBookReturnsNoContent() {
        var response = controller.deleteBook(4L);
        assertEquals(204, response.getStatusCode().value());
        verify(bookService).deleteBook(4L);
    }
}