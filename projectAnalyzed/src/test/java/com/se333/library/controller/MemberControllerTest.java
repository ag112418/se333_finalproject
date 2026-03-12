package com.se333.library.controller;

import com.se333.library.model.Member;
import com.se333.library.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberControllerTest {

    private MemberService memberService;
    private MemberController controller;

    @BeforeEach
    void setUp() {
        memberService = mock(MemberService.class);
        controller = new MemberController(memberService);
    }

    @Test
    void registerMemberReturnsCreated() {
        Member m = new Member("Name", "email@test.com");
        when(memberService.registerMember(m)).thenReturn(m);

        var response = controller.registerMember(m);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(m, response.getBody());
    }

    @Test
    void deleteMemberReturnsNoContent() {
        var response = controller.deleteMember(1L);
        assertEquals(204, response.getStatusCode().value());
        verify(memberService).deleteMember(1L);
    }

    @Test
    void getEndpointsReturnOk() {
        Member m = new Member("Name", "email@test.com");
        when(memberService.getAllMembers()).thenReturn(List.of(m));
        when(memberService.getMemberById(2L)).thenReturn(m);

        assertEquals(200, controller.getAllMembers().getStatusCode().value());
        assertEquals(m, controller.getMemberById(2L).getBody());
    }

    @Test
    void updateMemberReturnsOk() {
        Member m = new Member("Name", "email@test.com");
        when(memberService.updateMember(2L, m)).thenReturn(m);
        assertEquals(200, controller.updateMember(2L, m).getStatusCode().value());
    }
}