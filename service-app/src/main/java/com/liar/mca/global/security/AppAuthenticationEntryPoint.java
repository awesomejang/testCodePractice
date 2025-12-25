package com.liar.mca.global.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.dto.ComResultDto;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.global.error.ResponseCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class AppAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        ComResultDto responseDto;
//        UsernameNotFoundException exception = (UsernameNotFoundException) request.getAttribute("exception");
        Exception exception = (Exception) request.getAttribute("exception");
        if (exception != null) {
            responseDto = ComResultDto.fail(exception.getMessage(), ResponseCode.FORBIDDEN.getHttpStatus());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        } else {
            responseDto = ComResultDto.fail("인증에 실패하였습니다.", ResponseCode.FORBIDDEN.getHttpStatus());ComResultDto.builder();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
        ComResponseDto<Object> result = ComResponseDto.builder()
                .result(responseDto)
                .build();

        response.setContentType("application/json;charset=utf-8");
        response.getWriter().print(objectMapper.writeValueAsString(result));
    }
}
