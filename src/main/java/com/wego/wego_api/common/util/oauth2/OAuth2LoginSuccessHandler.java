// OAuth2LoginSuccessHandler.java
package com.wego.wego_api.common.util.oauth2;

import com.wego.wego_api.common.util.jwt.JwtToken;
import com.wego.wego_api.common.util.jwt.JwtTokenProvider;
import com.wego.wego_api.common.util.security.CustomUserDetails;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;

    // application.yml 에 프론트엔드 콜백 URL을 추가해야 합니다.
    // 예: app.oauth.redirect-url: http://localhost:3000/oauth/callback
    @Value("${app.oauth.redirect-url}")
    private String redirectUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        log.info("OAuth2 Login 성공! JWT 생성 후 프론트엔드로 리디렉션합니다.");
        CustomUserDetails oAuth2User = (CustomUserDetails) authentication.getPrincipal();
        JwtToken jwtToken = jwtTokenProvider.generateToken(authentication);

        // isFirstLogin 필드를 가져와서 신규 사용자인지 확인
        boolean isNewUser = oAuth2User.getMember().isFirstLogin();

        String targetUrl = UriComponentsBuilder.fromUriString(redirectUrl)
                .queryParam("accessToken", jwtToken.getAccessToken())
                .queryParam("refreshToken", jwtToken.getRefreshToken())
                .queryParam("isNewUser", isNewUser)
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}