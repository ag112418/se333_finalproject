package com.se333.library.exception;

public class BookNotAvailableException extends RuntimeException {
    public BookNotAvailableException(Long bookId) {
        super("Book with id " + bookId + " is not available for loan");
    }
}
