package com.wego.wego_api;

import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.entity.Provider;
import com.wego.wego_api.member.entity.Role;
import com.wego.wego_api.member.repository.MemberRepository;
import com.wego.wego_api.trip.entity.Country;
import com.wego.wego_api.trip.entity.Trip;
import com.wego.wego_api.trip.entity.TripMember;
import com.wego.wego_api.trip.entity.TripRole;
import com.wego.wego_api.trip.repository.TripRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class InitDataService {

    private final InitService initService;

    @PostConstruct
    public void init() {
        initService.dbInit();
    }

    @Component
    @Transactional
    @RequiredArgsConstructor
    static class InitService {
        private final MemberRepository memberRepository;
        private final TripRepository tripRepository;
        private final PasswordEncoder passwordEncoder;

        public void dbInit() {
            if (memberRepository.findByEmail("user1@example.com").isPresent()) {
                return;
            }

            // 1. 테스트용 회원 2명 생성
            Member memberA = Member.builder()
                    .email("user1@example.com")
                    .password(passwordEncoder.encode("password123"))
                    .nickname("테스터A")
                    .provider(Provider.LOCAL)
                    .role(Role.USER)
                    .build();
            memberA.setFirstLogin(false);

            Member memberB = Member.builder()
                    .email("user2@example.com")
                    .password(passwordEncoder.encode("password123"))
                    .nickname("테스터B")
                    .provider(Provider.LOCAL)
                    .role(Role.USER)
                    .build();
            memberB.setFirstLogin(false);

            memberRepository.save(memberA);
            memberRepository.save(memberB);

            // 2. 테스트용 여행 생성
            Trip trip = Trip.builder()
                    .title("일본 오사카 미식 여행")
                    .startDate(LocalDate.of(2025, 10, 26))
                    .endDate(LocalDate.of(2025, 10, 30))
                    .country(Country.JAPAN)
                    .build();

            // 3. 여행에 멤버 추가
            trip.addMember(memberA, TripRole.OWNER);
            trip.addMember(memberB, TripRole.MEMBER);

            // 4. 여행에 가상 참여자('게스트') 추가
            TripMember guest = TripMember.builder()
                    .trip(trip)
                    .guestNickname("비회원_김철수")
                    .role(TripRole.MEMBER)
                    .build();
            trip.getMembers().add(guest);

            tripRepository.save(trip);
        }
    }
}