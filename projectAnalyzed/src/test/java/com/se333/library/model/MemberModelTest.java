package com.se333.library.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemberModelTest {

    @Test
    void constructorAndAccessorsRoundTrip() {
        Member member = new Member("Name", "email@test.com");
        member.setId(11L);
        member.setName("Other");
        member.setEmail("other@test.com");
        member.setLoans(new java.util.ArrayList<>());

        assertEquals(11L, member.getId());
        assertEquals("Other", member.getName());
        assertEquals("other@test.com", member.getEmail());
        assertEquals(0, member.getLoans().size());
    }

    @Test
    void getActiveLoansCountCountsOnlyNotReturned() {
        Member member = new Member("Name", "email@test.com");

        Loan active = new Loan();
        active.setReturned(false);
        Loan returned = new Loan();
        returned.setReturned(true);

        member.getLoans().add(active);
        member.getLoans().add(returned);

        assertEquals(1, member.getActiveLoansCount());
    }
}