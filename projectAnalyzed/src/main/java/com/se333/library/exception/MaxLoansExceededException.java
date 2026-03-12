package com.se333.library.exception;

public class MaxLoansExceededException extends RuntimeException {
    public MaxLoansExceededException(Long memberId) {
        super("Member with id " + memberId + " has reached the maximum number of active loans (3)");
    }
}
