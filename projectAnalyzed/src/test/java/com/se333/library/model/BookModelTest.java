package com.se333.library.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BookModelTest {

    @Test
    void constructorAndAccessorsRoundTrip() {
        Book book = new Book("Title", "Author", "ISBN", 2000);

        book.setId(10L);
        book.setTitle("New Title");
        book.setAuthor("New Author");
        book.setIsbn("NEW");
        book.setYear(1999);
        book.setAvailable(false);

        assertEquals(10L, book.getId());
        assertEquals("New Title", book.getTitle());
        assertEquals("New Author", book.getAuthor());
        assertEquals("NEW", book.getIsbn());
        assertEquals(1999, book.getYear());
        assertFalse(book.isAvailable());
    }
}
