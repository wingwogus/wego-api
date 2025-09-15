package com.wego.wego_api.common.util.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wego.wego_api.common.exception.ErrorCode;
import com.wego.wego_api.common.util.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        // 인증되지 않은 사용자의 접근 시 호출됩니다.
        setErrorResponse(response, ErrorCode.UNAUTHORIZED_ACCESS);
    }

    private void setErrorResponse(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(errorCode.getStatus().value());

        ApiResponse<Void> apiResponse = ApiResponse.error(errorCode.getMessage());

        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}