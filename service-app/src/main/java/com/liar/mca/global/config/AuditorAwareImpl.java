package com.liar.mca.global.config;

import com.liar.mca.domain.Member;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.service.MemberDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AuditorAwareImpl implements AuditorAware<Member> {

    private final MemberDomainService memberDomainService;

    @Override
    @NonNull
    public Optional<Member> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof AppUserDetails)) {
            return Optional.empty();
        }

        AppUserDetails appUserDetails = (AppUserDetails) authentication.getPrincipal();
        return memberDomainService.findByIdx(appUserDetails.getIdx());
    }
}