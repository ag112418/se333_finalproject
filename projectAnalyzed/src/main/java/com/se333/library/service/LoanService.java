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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    public static final int MAX_LOANS_PER_MEMBER = 3;
    public static final int DEFAULT_LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public LoanService(LoanRepository loanRepository,
                       BookRepository bookRepository,
                       MemberRepository memberRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Loan borrowBook(Long bookId, Long memberId) {
        return borrowBook(bookId, memberId, DEFAULT_LOAN_DAYS);
    }

    @Transactional
    public Loan borrowBook(Long bookId, Long memberId, int loanDays) {
        if (loanDays <= 0) {
            throw new IllegalArgumentException("Loan days must be positive");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(bookId);
        }

        long activeLoans = loanRepository.countByMemberIdAndReturnedFalse(memberId);
        if (activeLoans >= MAX_LOANS_PER_MEMBER) {
            throw new MaxLoansExceededException(memberId);
        }

        book.setAvailable(false);
        bookRepository.save(book);

        Loan loan = new Loan(book, member, LocalDate.now(), loanDays);
        return loanRepository.save(loan);
    }

    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));

        if (loan.isReturned()) {
            throw new IllegalStateException("This loan has already been returned");
        }

        loan.setReturned(true);
        loan.setReturnDate(LocalDate.now());

        Book book = loan.getBook();
        book.setAvailable(true);
        bookRepository.save(book);

        return loanRepository.save(loan);
    }

    public List<Loan> getActiveLoans() {
        return loanRepository.findByReturnedFalse();
    }

    public List<Loan> getLoansByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new MemberNotFoundException(memberId);
        }
        return loanRepository.findByMemberId(memberId);
    }

    public List<Loan> getLoansByBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new BookNotFoundException(bookId);
        }
        return loanRepository.findByBookId(bookId);
    }

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public boolean isBookOnLoan(Long bookId) {
        return loanRepository.findByBookIdAndReturnedFalse(bookId).isPresent();
    }
}
