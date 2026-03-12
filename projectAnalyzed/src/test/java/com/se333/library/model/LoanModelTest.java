package com.se333.library.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanModelTest {

    @Test
    void constructorSetsDueDateAndDefaults() {
        Loan loan = new Loan(new Book("T", "A", "I", 2000), new Member("M", "m@test.com"), LocalDate.now(), 7);
        assertEquals(LocalDate.now().plusDays(7), loan.getDueDate());
        assertFalse(loan.isReturned());
    }

    @Test
    void isOverdueFalseWhenReturned() {
        Loan loan = new Loan();
        loan.setReturned(true);
        loan.setDueDate(LocalDate.now().minusDays(5));
        assertFalse(loan.isOverdue());
    }

    @Test
    void getDaysOverduePositiveWhenPastDueAndNotReturned() {
        Loan loan = new Loan();
        loan.setReturned(false);
        loan.setDueDate(LocalDate.now().minusDays(3));
        assertTrue(loan.getDaysOverdue() >= 3);
    }

    @Test
    void getDaysOverdueZeroWhenNotOverdue() {
        Loan loan = new Loan();
        loan.setReturned(false);
        loan.setDueDate(LocalDate.now().plusDays(1));
        assertEquals(0, loan.getDaysOverdue());
    }

    @Test
    void accessorsRoundTrip() {
        Loan loan = new Loan();
        Book book = new Book("T", "A", "I", 2000);
        Member member = new Member("N", "e@test.com");
        LocalDate date = LocalDate.now();

        loan.setId(7L);
        loan.setBook(book);
        loan.setMember(member);
        loan.setLoanDate(date);
        loan.setDueDate(date.plusDays(2));
        loan.setReturnDate(date.plusDays(1));

        assertEquals(7L, loan.getId());
        assertEquals(book, loan.getBook());
        assertEquals(member, loan.getMember());
        assertEquals(date, loan.getLoanDate());
        assertEquals(date.plusDays(2), loan.getDueDate());
        assertEquals(date.plusDays(1), loan.getReturnDate());
    }
}