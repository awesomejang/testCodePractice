package com.liar.mca.service;

import com.liar.mca.domain.Member;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemberDomainService {
    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public Member findByEmail(String email) {
        return memberRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Member findByIdxOrThrow(Long idx) {
        return memberRepository.findById(idx).orElseThrow(() -> new RestBadRequestException("존재하지 않는 회원입니다."));
    }

    @Transactional(readOnly = true)
    public Member findActiveByIdxOrThrow(Long idx) {
        Optional<Member> optionalMember = memberRepository.findById(idx);
        Member member = optionalMember.orElseThrow(() -> new RestBadRequestException("존재하지 않는 회원입니다."));
        if (!member.isActive()) {
            throw new RestBadRequestException("비활성화된 회원입니다.");
        }

        return member;
    }

    @Transactional(readOnly = true)
    public Optional<Member> findByIdx(Long idx) {
        return memberRepository.findById(idx);
    }

    @Transactional
    public Member save(Member member) {
        return memberRepository.save(member);
    }
}
