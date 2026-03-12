package com.se333.library.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBookNotFoundReturns404Body() {
        var response = handler.handleBookNotFound(new BookNotFoundException(1L));
        assertEquals(404, response.getStatusCode().value());
        assertEquals("Not Found", response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void handleIllegalArgumentReturns400() {
        var response = handler.handleIllegalArgument(new IllegalArgumentException("bad"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("bad", response.getBody().get("message"));
    }

    @Test
    void handleIllegalStateReturns409() {
        var response = handler.handleIllegalState(new IllegalStateException("conflict"));
        assertEquals(409, response.getStatusCode().value());
        assertEquals("conflict", response.getBody().get("message"));
    }

    @Test
    void handleMemberNotFoundReturns404() {
        var response = handler.handleMemberNotFound(new MemberNotFoundException(9L));
        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void handleBookNotAvailableReturns409() {
        var response = handler.handleBookNotAvailable(new BookNotAvailableException(5L));
        assertEquals(409, response.getStatusCode().value());
    }

    @Test
    void handleMaxLoansReturns409() {
        var response = handler.handleMaxLoans(new MaxLoansExceededException(5L));
        assertEquals(409, response.getStatusCode().value());
    }
}