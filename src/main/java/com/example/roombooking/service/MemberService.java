package com.example.roombooking.service;

import com.example.roombooking.entity.Member;
import com.example.roombooking.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MemberService {

    @Autowired
    private MemberRepository memberRepository;

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Optional<Member> getMemberById(Long memberId) {
        return memberRepository.findById(memberId);
    }

    public Member createMember(Member member) {
        return memberRepository.save(member);
    }

    public Member updateMember(Long memberId, Member member) {
        if (memberRepository.existsById(memberId)) {
            member.setId(memberId);
            return memberRepository.save(member);
        }
        return null;
    }

    public void deleteMember(Long memberId) {
        memberRepository.deleteById(memberId);
    }
}
