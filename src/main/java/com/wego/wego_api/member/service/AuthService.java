package com.wego.wego_api.member.service;

import com.wego.wego_api.common.exception.BusinessException;
import com.wego.wego_api.common.exception.ErrorCode;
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
public class AuthService {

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
                .orElseThrow(() -> new BusinessException(ErrorCode.EMAIL_NOT_VERIFIED));

        if (!isSuccess.equals("true")) {
            throw new BusinessException(ErrorCode.EMAIL_NOT_VERIFIED);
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
        String title = "WeGo 이메일 인증 번호";
        String authCode = createCode();
        mailService.sendEmail(toEmail, title, authCode);
        // 이메일 인증 요청 시 인증 번호 Redis에 저장 ( key = "AuthCode " + Email / value = AuthCode )
        redisService.setValues(AUTH_CODE_PREFIX + toEmail,
                authCode, Duration.ofMillis(authCodeExpirationMillis));
    }

    public void logout(String email) {
        Optional<String> refreshToken = redisService.getValues("RT:" + email);
        if (refreshToken.isEmpty()) {
            throw new BusinessException(ErrorCode.ALREADY_LOGGED_OUT);
        }

        redisService.deleteValues("RT:" + email);
    }

    public void checkDuplicatedNickname(MemberDto.VerifiedNicknameRequest request) {
        memberRepository.findByNickname(request.nickname())
                .ifPresent(m -> {throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);});
    }

    public void verifiedCode(MemberDto.VerifiedRequest request) {
        String email = request.email();
        String authCode = request.code();

        this.checkDuplicatedEmail(email);
        String redisAuthCode = redisService.getValues(AUTH_CODE_PREFIX + email)
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_CODE_NOT_FOUND));

        if (!redisAuthCode.equals(authCode)) {
            throw new BusinessException(ErrorCode.AUTH_CODE_MISMATCH);
        }

        redisService.setValues(VERIFIED_EMAIL_PREFIX + email, "true");
    }

    private void checkDuplicatedEmail(String email) {
        Optional<Member> member = memberRepository.findByEmail(email);
        if (member.isPresent()) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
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
            throw new BusinessException(ErrorCode.CODE_GENERATION_ERROR);
        }
    }
}
