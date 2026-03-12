package com.se333.library.service;

import com.se333.library.exception.MemberNotFoundException;
import com.se333.library.model.Member;
import com.se333.library.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    public Member getMemberByEmail(String email) {
        return memberRepository.findByEmail(email)
                .orElseThrow(() -> new MemberNotFoundException(
                        Long.parseLong("-1"))); // will be caught as not found
    }

    public Member registerMember(Member member) {
        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new IllegalArgumentException("A member with email " + member.getEmail() + " already exists");
        }
        return memberRepository.save(member);
    }

    public Member updateMember(Long id, Member updatedMember) {
        Member existing = getMemberById(id);
        existing.setName(updatedMember.getName());
        // Note: email update intentionally not supported to preserve uniqueness
        return memberRepository.save(existing);
    }

    public void deleteMember(Long id) {
        Member member = getMemberById(id);
        if (member.getActiveLoansCount() > 0) {
            throw new IllegalStateException("Cannot delete a member with active loans");
        }
        memberRepository.delete(member);
    }
}
