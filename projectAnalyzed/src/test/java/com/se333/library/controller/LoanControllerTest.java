package com.se333.library.controller;

import com.se333.library.model.Loan;
import com.se333.library.service.LoanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoanControllerTest {

    private LoanService loanService;
    private LoanController controller;

    @BeforeEach
    void setUp() {
        loanService = mock(LoanService.class);
        controller = new LoanController(loanService);
    }

    @Test
    void borrowBookReturnsCreated() {
        Loan loan = new Loan();
        when(loanService.borrowBook(1L, 2L)).thenReturn(loan);

        var response = controller.borrowBook(1L, 2L);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(loan, response.getBody());
    }

    @Test
    void getAllLoansReturnsOk() {
        when(loanService.getAllLoans()).thenReturn(List.of());
        assertEquals(200, controller.getAllLoans().getStatusCode().value());
    }

    @Test
    void getFilteredLoanEndpointsReturnOk() {
        when(loanService.getActiveLoans()).thenReturn(List.of());
        when(loanService.getLoansByMember(2L)).thenReturn(List.of());
        when(loanService.getLoansByBook(3L)).thenReturn(List.of());

        assertEquals(200, controller.getActiveLoans().getStatusCode().value());
        assertEquals(200, controller.getLoansByMember(2L).getStatusCode().value());
        assertEquals(200, controller.getLoansByBook(3L).getStatusCode().value());
    }

    @Test
    void borrowCustomReturnsCreated() {
        Loan loan = new Loan();
        when(loanService.borrowBook(1L, 2L, 21)).thenReturn(loan);
        assertEquals(201, controller.borrowBookCustomDays(1L, 2L, 21).getStatusCode().value());
    }

    @Test
    void returnBookReturnsOk() {
        Loan loan = new Loan();
        when(loanService.returnBook(5L)).thenReturn(loan);
        assertEquals(200, controller.returnBook(5L).getStatusCode().value());
    }
}