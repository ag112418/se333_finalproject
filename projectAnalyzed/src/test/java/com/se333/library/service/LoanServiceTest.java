package com.se333.library.service;

import com.se333.library.exception.BookNotAvailableException;
import com.se333.library.exception.BookNotFoundException;
import com.se333.library.exception.MaxLoansExceededException;
import com.se333.library.exception.MemberNotFoundException;
import com.se333.library.model.Book;
import com.se333.library.model.Loan;
import com.se333.library.model.Member;
import com.se333.library.repository.BookRepository;
import com.se333.library.repository.LoanRepository;
import com.se333.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private MemberRepository memberRepository;

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanService(loanRepository, bookRepository, memberRepository);
    }

    @Test
    void borrowBookThrowsWhenLoanDaysInvalid() {
        assertThrows(IllegalArgumentException.class, () -> loanService.borrowBook(1L, 2L, 0));
    }

    @Test
    void borrowBookDefaultDaysDelegatesToOverload() {
        Book book = new Book("T", "A", "I", 2000);
        Member member = new Member("M", "m@test.com");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(loanRepository.countByMemberIdAndReturnedFalse(2L)).thenReturn(0L);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.borrowBook(1L, 2L);
        assertEquals(LocalDate.now().plusDays(LoanService.DEFAULT_LOAN_DAYS), loan.getDueDate());
    }

    @Test
    void borrowBookThrowsWhenBookMissing() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> loanService.borrowBook(1L, 2L, 3));
    }

    @Test
    void borrowBookThrowsWhenMemberMissing() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(new Book("T", "A", "I", 2000)));
        when(memberRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundException.class, () -> loanService.borrowBook(1L, 2L, 3));
    }

    @Test
    void borrowBookThrowsWhenUnavailable() {
        Book book = new Book("T", "A", "I", 2000);
        book.setAvailable(false);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(new Member("M", "m@test.com")));

        assertThrows(BookNotAvailableException.class, () -> loanService.borrowBook(1L, 2L, 3));
    }

    @Test
    void borrowBookThrowsWhenMaxLoansExceeded() {
        Book book = new Book("T", "A", "I", 2000);
        Member member = new Member("M", "m@test.com");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(loanRepository.countByMemberIdAndReturnedFalse(2L)).thenReturn(3L);

        assertThrows(MaxLoansExceededException.class, () -> loanService.borrowBook(1L, 2L, 7));
    }

    @Test
    void borrowBookSucceedsAndSetsBookUnavailable() {
        Book book = new Book("T", "A", "I", 2000);
        Member member = new Member("M", "m@test.com");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(loanRepository.countByMemberIdAndReturnedFalse(2L)).thenReturn(0L);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.borrowBook(1L, 2L, 10);

        assertFalse(loan.getBook().isAvailable());
        assertEquals(LocalDate.now().plusDays(10), loan.getDueDate());
    }

    @Test
    void returnBookThrowsWhenAlreadyReturned() {
        Loan loan = new Loan(new Book("T", "A", "I", 2000), new Member("M", "m@test.com"), LocalDate.now(), 7);
        loan.setReturned(true);
        when(loanRepository.findById(4L)).thenReturn(Optional.of(loan));

        assertThrows(IllegalStateException.class, () -> loanService.returnBook(4L));
    }

    @Test
    void returnBookThrowsWhenLoanMissing() {
        when(loanRepository.findById(4L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> loanService.returnBook(4L));
    }

    @Test
    void returnBookMarksLoanReturnedAndBookAvailable() {
        Book book = new Book("T", "A", "I", 2000);
        book.setAvailable(false);
        Loan loan = new Loan(book, new Member("M", "m@test.com"), LocalDate.now().minusDays(2), 7);

        when(loanRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = loanService.returnBook(5L);

        assertTrue(result.isReturned());
        assertEquals(LocalDate.now(), result.getReturnDate());
        assertTrue(result.getBook().isAvailable());
    }

    @Test
    void getLoansByMemberThrowsWhenMemberMissing() {
        when(memberRepository.existsById(7L)).thenReturn(false);
        assertThrows(MemberNotFoundException.class, () -> loanService.getLoansByMember(7L));
    }

    @Test
    void getLoansByMemberReturnsWhenMemberExists() {
        when(memberRepository.existsById(7L)).thenReturn(true);
        when(loanRepository.findByMemberId(7L)).thenReturn(List.of());
        assertEquals(0, loanService.getLoansByMember(7L).size());
    }

    @Test
    void getLoansByBookThrowsWhenBookMissing() {
        when(bookRepository.existsById(8L)).thenReturn(false);
        assertThrows(BookNotFoundException.class, () -> loanService.getLoansByBook(8L));
    }

    @Test
    void getLoansByBookReturnsWhenBookExists() {
        when(bookRepository.existsById(8L)).thenReturn(true);
        when(loanRepository.findByBookId(8L)).thenReturn(List.of());
        assertEquals(0, loanService.getLoansByBook(8L).size());
    }

    @Test
    void getAllLoansDelegatesToRepository() {
        when(loanRepository.findAll()).thenReturn(List.of());
        assertEquals(0, loanService.getAllLoans().size());
    }

    @Test
    void getActiveLoansDelegatesToRepository() {
        when(loanRepository.findByReturnedFalse()).thenReturn(List.of());
        assertEquals(0, loanService.getActiveLoans().size());
    }

    @Test
    void isBookOnLoanReturnsRepositoryState() {
        when(loanRepository.findByBookIdAndReturnedFalse(9L)).thenReturn(Optional.of(new Loan()));
        assertTrue(loanService.isBookOnLoan(9L));
    }

    @Test
    void isBookOnLoanFalseWhenNoActiveLoan() {
        when(loanRepository.findByBookIdAndReturnedFalse(9L)).thenReturn(Optional.empty());
        assertFalse(loanService.isBookOnLoan(9L));
    }
}