package com.wego.wego_api.member.service;

import com.wego.wego_api.common.util.security.SecurityUtil;
import com.wego.wego_api.common.util.jwt.JwtToken;
import com.wego.wego_api.common.util.jwt.JwtTokenProvider;
import com.wego.wego_api.common.util.service.MailService;
import com.wego.wego_api.common.util.service.RedisService;
import com.wego.wego_api.member.dto.MemberDto;
import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.entity.Provider;
import com.wego.wego_api.member.entity.Role;
import com.wego.wego_api.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final MailService mailService;
    private final RedisService redisService;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String AUTH_CODE_PREFIX = "AuthCode ";
    private static final String VERIFIED_EMAIL_PREFIX = "VerifiedEmail ";

    @Value("${spring.mail.auth-code-expiration-millis}")
    private long authCodeExpirationMillis;

    public JwtToken login(MemberDto.LoginRequest request) {
        /// 1. username + password 를 기반으로 Authentication 객체 생성
        // 이때 authentication 은 인증 여부를 확인하는 authenticated 값이 false
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password());

        // 2. 실제 검증. authenticate() 메서드를 통해 요청된 Member 에 대한 검증 진행
        // authenticate 메서드가 실행될 때 CustomUserDetailsService 에서 만든 loadUserByUsername 메서드 실행
        Authentication authentication =
                authenticationManagerBuilder.getObject().authenticate(authenticationToken);

        // 3. 인증 정보를 기반으로 JWT 토큰 생성
        return jwtTokenProvider.generateToken(authentication);
    }

    public JwtToken reissue(MemberDto.ReissueRequest request) {
        jwtTokenProvider.validateToken(request.refreshToken());

        // 4. 새 토큰 생성
        return jwtTokenProvider.reissueToken(request.accessToken(), request.refreshToken());
    }

    public void signUp(MemberDto.SignUpRequest request) {
        String isSuccess = redisService.getValues(VERIFIED_EMAIL_PREFIX + request.email())
                .orElseThrow(() -> new IllegalArgumentException("인증되지 않은 이메일입니다."));

        if (!isSuccess.equals("true")) {
            throw new IllegalArgumentException("인증되지 않은 이메일입니다.");
        }

        Member member = Member.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .provider(Provider.LOCAL)
                .role(Role.USER)
                .build();

        memberRepository.save(member);
    }

    public void sendCodeToEmail(String toEmail) {
        checkDuplicatedEmail(toEmail);
        String title = "RamenLog 이메일 인증 번호";
        String authCode = createCode();
        mailService.sendEmail(toEmail, title, authCode);
        // 이메일 인증 요청 시 인증 번호 Redis에 저장 ( key = "AuthCode " + Email / value = AuthCode )
        redisService.setValues(AUTH_CODE_PREFIX + toEmail,
                authCode, Duration.ofMillis(authCodeExpirationMillis));
    }

    public void logout(String email) {
        Optional<String> refreshToken = redisService.getValues("RT:" + email);
        if (refreshToken.isEmpty()) {
            throw new IllegalArgumentException("로그인되어 있지 않은 상태입니다");
        }

        redisService.deleteValues("RT:" + email);
    }

    public void checkDuplicatedNickname(MemberDto.VerifiedNicknameRequest request) {
        memberRepository.findByNickname(request.nickname())
                .ifPresent(m -> {throw new IllegalArgumentException(request.nickname());});
    }

    public void verifiedCode(MemberDto.VerifiedRequest request) {
        String email = request.email();
        String authCode = request.code();

        this.checkDuplicatedEmail(email);
        String redisAuthCode = redisService.getValues(AUTH_CODE_PREFIX + email)
                .orElseThrow(() -> new IllegalArgumentException("인증코드가 존재하지 않습니다. 다시 요청해주세요."));

        if (!redisAuthCode.equals(authCode)) {
            throw new IllegalArgumentException("인증코드가 일치하지 않습니다.");
        }

        redisService.setValues(VERIFIED_EMAIL_PREFIX + email, "true");
    }

    public MemberDto.Response getMemberInfo() {
        Member member = memberRepository.findById(SecurityUtil.getCurrentMemberId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        MemberDto.Response responseDto = MemberDto.Response.from(member);

        if (member.isFirstLogin()) {
            member.setFirstLogin(false); // Member 엔티티에 @Setter 추가 필요
        }

        return responseDto;
    }

    private void checkDuplicatedEmail(String email) {
        Optional<Member> member = memberRepository.findByEmail(email);
        if (member.isPresent()) {
            throw new IllegalArgumentException(email);
        }
    }

    private String createCode() {
        int lenth = 6;
        try {
            Random random = SecureRandom.getInstanceStrong();
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < lenth; i++) {
                builder.append(random.nextInt(10));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("코드 생성 오류 발생");
        }
    }
}
