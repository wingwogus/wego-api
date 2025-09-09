package com.wego.wego_api.member.repository;

import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member,Long> {
    Optional<Member> findByNickname(String nickname);
    Optional<Member> findByEmail(String email);

    Optional<Member> findByProviderAndProviderId(Provider attr0, String providerId);
}
