package com.liar.mca.domain.auth.service;

import com.liar.mca.domain.Member;
import com.liar.mca.domain.auth.dto.LoginRequestDto;
import com.liar.mca.domain.auth.dto.RefreshTokenRequestDto;
import com.liar.mca.domain.auth.dto.SignupRequestDto;
import com.liar.mca.domain.auth.dto.TokenResponseDto;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.member.MemberStatusType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.global.security.TokenPair;
import com.liar.mca.global.security.TokenService;
import com.liar.mca.repository.MemberRepository;
import com.liar.mca.service.MemberDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    private final MemberDomainService memberDomainService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Transactional
    public TokenResponseDto signup(SignupRequestDto request) {
        if (memberDomainService.findByEmail(request.getEmail()) != null) {
            throw new RestBadRequestException("이미 존재하는 이메일입니다.");
        }

        Member member = Member.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .status(MemberStatusType.ACTIVE)
                .role(MemberRoleType.CLIENT)
                .build();

        Member savedMember = memberDomainService.save(member);

        TokenPair tokenPair = tokenService.generateTokenPair(savedMember.getIdx());

        log.debug("새로운 회원 가입: {}", savedMember.getEmail());

        return TokenResponseDto.of(member.getIdx(),tokenPair.getAccessToken(), tokenPair.getRefreshToken());
    }

    public TokenResponseDto login(LoginRequestDto request) {
        Member member = memberDomainService.findByEmail(request.getEmail());

        if (member == null) {
            throw new RestBadRequestException("존재하지 않는 이메일입니다.");
        }

        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new RestBadRequestException("비밀번호가 일치하지 않습니다.");
        }

        if (MemberStatusType.ACTIVE != member.getStatus()) {
            throw new RestBadRequestException("로그인이 불가능한 상태입니다.");
        }

        if (member.isDeleted()) {
            throw new RestBadRequestException("탈퇴한 회원입니다.");
        }

        TokenPair tokenPair = tokenService.generateTokenPair(member.getIdx());

        log.info("로그인 성공: {}", member.getEmail());

        return TokenResponseDto.of(member.getIdx(), tokenPair.getAccessToken(), tokenPair.getRefreshToken());
    }

    // TODO: memberIdx 추가
    public TokenResponseDto refreshToken(RefreshTokenRequestDto request) {

        TokenPair tokenPair = tokenService.refreshTokens(request.getRefreshToken());
        return TokenResponseDto.of(null, tokenPair.getAccessToken(), tokenPair.getRefreshToken());
    }

    public void logout(Long memberIdx) {
        tokenService.revokeAllTokens(memberIdx);
        log.info("로그아웃 처리: memberIdx={}", memberIdx);
    }
}