package com.se333.library.service;

import com.se333.library.exception.MemberNotFoundException;
import com.se333.library.model.Member;
import com.se333.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberService = new MemberService(memberRepository);
    }

    @Test
    void getMemberByIdThrowsWhenMissing() {
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundException.class, () -> memberService.getMemberById(1L));
    }

    @Test
    void getMemberByIdReturnsWhenPresent() {
        Member member = new Member("A", "a@test.com");
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        assertEquals(member, memberService.getMemberById(1L));
    }

    @Test
    void registerMemberThrowsOnDuplicateEmail() {
        Member member = new Member("A", "a@test.com");
        when(memberRepository.existsByEmail("a@test.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> memberService.registerMember(member));
    }

    @Test
    void registerMemberSavesWhenUnique() {
        Member member = new Member("A", "a@test.com");
        when(memberRepository.existsByEmail("a@test.com")).thenReturn(false);
        when(memberRepository.save(member)).thenReturn(member);
        assertEquals(member, memberService.registerMember(member));
    }

    @Test
    void updateMemberUpdatesOnlyName() {
        Member existing = new Member("Old", "old@test.com");
        Member update = new Member("New", "new@test.com");
        when(memberRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Member result = memberService.updateMember(2L, update);

        assertEquals("New", result.getName());
        assertEquals("old@test.com", result.getEmail());
    }

    @Test
    void deleteMemberThrowsWhenActiveLoansExist() {
        Member member = new Member("A", "a@test.com");
        member.getLoans().add(new com.se333.library.model.Loan());
        when(memberRepository.findById(3L)).thenReturn(Optional.of(member));

        assertThrows(IllegalStateException.class, () -> memberService.deleteMember(3L));
        verify(memberRepository, never()).delete(any(Member.class));
    }

    @Test
    void deleteMemberDeletesWhenNoActiveLoans() {
        Member member = new Member("A", "a@test.com");
        when(memberRepository.findById(3L)).thenReturn(Optional.of(member));
        memberService.deleteMember(3L);
        verify(memberRepository).delete(member);
    }

    @Test
    void getMemberByEmailThrowsWhenMissing() {
        when(memberRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundException.class,
                () -> memberService.getMemberByEmail("nobody@test.com"));
    }

    @Test
    void getMemberByEmailReturnsWhenPresent() {
        Member member = new Member("A", "a@test.com");
        when(memberRepository.findByEmail("a@test.com")).thenReturn(Optional.of(member));
        assertEquals(member, memberService.getMemberByEmail("a@test.com"));
    }

    @Test
    void getAllMembersDelegatesToRepository() {
        when(memberRepository.findAll()).thenReturn(List.of());
        assertEquals(0, memberService.getAllMembers().size());
    }
}