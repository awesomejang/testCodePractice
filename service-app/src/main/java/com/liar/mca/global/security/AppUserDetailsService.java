package com.liar.mca.global.security;

import com.liar.mca.domain.Member;
import com.liar.mca.service.MemberDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class AppUserDetailsService implements UserDetailsService {
    private final MemberDomainService memberDomainService;

    public UserDetails loadUserByIdx(Long idx) {
        Member member = memberDomainService.findByIdxOrThrow(idx);

        return AppUserDetails.builder()
                .idx(member.getIdx())
                .email(member.getEmail())
                .status(member.getStatus())
                .deleted(member.isDeleted())
                .role(member.getRole())
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // email or username
        Member member = memberDomainService.findByEmail(email);

        return AppUserDetails.builder()
                .idx(member.getIdx())
                .email(member.getEmail())
                .status(member.getStatus())
                .deleted(member.isDeleted())
                .role(member.getRole())
                .build();
    }
}
