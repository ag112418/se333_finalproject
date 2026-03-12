package com.se333.library.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionTest {

    @Test
    void customExceptionsContainExpectedMessages() {
        assertTrue(new BookNotAvailableException(1L).getMessage().contains("1"));
        assertTrue(new BookNotFoundException(2L).getMessage().contains("2"));
        assertTrue(new BookNotFoundException("x").getMessage().contains("x"));
        assertTrue(new MemberNotFoundException(3L).getMessage().contains("3"));
        assertTrue(new MaxLoansExceededException(4L).getMessage().contains("4"));
    }
}