package com.liar.mca.global.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.dto.ComResultDto;
import com.liar.mca.global.error.ResponseCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class AppAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        ComResultDto comResultDto = ComResultDto.of(ResponseCode.FORBIDDEN);
        ComResponseDto<Void> result = ComResponseDto.<Void>builder()
                .result(comResultDto)
                .body(null)
                .build();

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().print(objectMapper.writeValueAsString(result));
    }
}
