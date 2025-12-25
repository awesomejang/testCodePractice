package com.liar.mca.global.security;

import com.liar.mca.exception.RestBadRequestException;
import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthRequestFilter extends OncePerRequestFilter {

    private final String[] permitUrl;
    private final AppUserDetailsService appUserDetailsService;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(@Nonnull HttpServletRequest request, @Nonnull HttpServletResponse response, @Nonnull FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        if (isPermittedArea(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = jwtTokenProvider.getBearerToken(request).orElseThrow(() -> new UsernameNotFoundException("접근 권한이 없습니다."));
            Long memberIdx = jwtTokenProvider.getMemberIdxFromToken(token);
            UserDetails userDetails = appUserDetailsService.loadUserByIdx(memberIdx);
            if (!userDetails.isEnabled()) {
                throw new DisabledException("사용자 계정이 비활성화 되었습니다.");
            }

            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authToken.setDetails(new WebAuthenticationDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
            filterChain.doFilter(request, response);
        } catch (UsernameNotFoundException | DisabledException e) {
            request.setAttribute("exception", e);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    private boolean isPermittedArea(String requestURI) {
        AntPathMatcher pathMatcher = new AntPathMatcher();
        return Arrays.stream(permitUrl).anyMatch(pattern -> pathMatcher.match(pattern, requestURI));
    }
}
