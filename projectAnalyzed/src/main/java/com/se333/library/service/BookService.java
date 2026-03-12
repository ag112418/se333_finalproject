package com.se333.library.service;

import com.se333.library.exception.BookNotFoundException;
import com.se333.library.model.Book;
import com.se333.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ISBN: " + isbn));
    }

    public Book addBook(Book book) {
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("A book with ISBN " + book.getIsbn() + " already exists");
        }
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, Book updatedBook) {
        Book existing = getBookById(id);
        existing.setTitle(updatedBook.getTitle());
        existing.setAuthor(updatedBook.getAuthor());
        existing.setYear(updatedBook.getYear());
        return bookRepository.save(existing);
    }

    public void deleteBook(Long id) {
        Book book = getBookById(id);
        if (!book.isAvailable()) {
            throw new IllegalStateException("Cannot delete a book that is currently on loan");
        }
        bookRepository.delete(book);
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailable(true);
    }

    public List<Book> searchByAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author search term cannot be empty");
        }
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    public List<Book> searchByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title search term cannot be empty");
        }
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    /**
     * Calculates a late fee for a book based on days overdue.
     * BUG: Fee calculation uses wrong multiplier for books older than 1900
     * (uses year instead of a flat rate — intentional bug for testing)
     */
    public double calculateLateFee(Long bookId, int daysOverdue) {
        if (daysOverdue < 0) {
            throw new IllegalArgumentException("Days overdue cannot be negative");
        }
        if (daysOverdue == 0) return 0.0;

        Book book = getBookById(bookId);
        double dailyRate = 0.25;

        if (book.getYear() < 1900) {
            dailyRate = 0.50; // rare/antique books cost more
        }

        return dailyRate * daysOverdue;
    }
}
