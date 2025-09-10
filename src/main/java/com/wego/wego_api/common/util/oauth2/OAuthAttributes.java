package com.wego.wego_api.common.util.oauth2;

import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.entity.Provider;
import com.wego.wego_api.member.entity.Role;
import lombok.Builder;

import java.util.Map;
import java.util.UUID;

public record OAuthAttributes(
        Map<String, Object> attributes,
        String nameAttributeKey,
        String name,
        String email,
        String picture,
        Provider provider) {
    @Builder
    public OAuthAttributes {}

    public static OAuthAttributes of(String registrationId, String userNameAttributeName, Map<String, Object> attributes) {
        if ("google".equals(registrationId)) {
            return ofGoogle(userNameAttributeName, attributes);
        }
        if ("kakao".equals(registrationId)) {
            return ofKakao("id", attributes);
        }
        throw new IllegalArgumentException("지원하지 않는 소셜 로그인입니다: " + registrationId);
    }

    private static OAuthAttributes ofGoogle(String userNameAttributeName, Map<String, Object> attributes) {
        return OAuthAttributes.builder()
                .name((String) attributes.get("name"))
                .email((String) attributes.get("email"))
                .picture((String) attributes.get("picture"))
                .attributes(attributes)
                .nameAttributeKey(userNameAttributeName)
                .provider(Provider.GOOGLE)
                .build();
    }

    private static OAuthAttributes ofKakao(String userNameAttributeName, Map<String, Object> attributes) {
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");

        if (kakaoAccount == null || profile == null) {
            throw new IllegalArgumentException("카카오 인증 정보가 올바르지 않습니다.");
        }

        return new OAuthAttributes(
                attributes,
                userNameAttributeName,
                (String) profile.get("nickname"),
                (String) kakaoAccount.get("email"),
                (String) profile.get("profile_image_url"),
                Provider.KAKAO
        );
    }

    public Member toEntity(String providerId) {
        return Member.builder()
                .nickname(name) // 소셜 프로필의 닉네임을 그대로 사용
                .email(email)
                .password(UUID.randomUUID().toString()) // 비밀번호는 랜덤 생성
                .avatar(picture)
                .role(Role.USER) // 기본 권한
                .provider(Provider.KAKAO)
                .providerId(providerId)
                .isFirstLogin(true)
                .build();
    }
}