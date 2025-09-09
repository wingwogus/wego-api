package com.wego.wego_api.common.util.oauth2;

import com.wego.wego_api.common.util.security.CustomUserDetails;
import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.entity.Provider;
import com.wego.wego_api.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final MemberRepository memberRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String userNameAttributeName = userRequest.getClientRegistration().getProviderDetails()
                .getUserInfoEndpoint().getUserNameAttributeName();

        OAuthAttributes attributes = OAuthAttributes.of(registrationId, userNameAttributeName, oAuth2User.getAttributes());

        String providerId = String.valueOf(oAuth2User.getAttributes().get(userNameAttributeName));

        Member member = saveOrUpdate(attributes, providerId);

        return new CustomUserDetails(member, oAuth2User.getAttributes());
    }

    private Member saveOrUpdate(OAuthAttributes attributes, String providerId) {
        if (attributes.email() == null || attributes.email().isEmpty()) {
            throw new OAuth2AuthenticationException("OAuth2 provider에서 이메일을 가져올 수 없습니다.");
        }

        return memberRepository.findByProviderAndProviderId(Provider.KAKAO, providerId)
                .orElseGet(() -> {
                    // DB에 없는 사용자라면, DTO의 toEntity를 이용해 새로운 Member를 생성하고 저장
                    Member newMember = attributes.toEntity(providerId);
                    return memberRepository.save(newMember);
                });
    }
}
