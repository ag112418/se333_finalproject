package com.se333.library.repository;

import com.se333.library.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberId(Long memberId);
    List<Loan> findByBookId(Long bookId);
    List<Loan> findByReturnedFalse();
    Optional<Loan> findByBookIdAndReturnedFalse(Long bookId);
    long countByMemberIdAndReturnedFalse(Long memberId);
}
