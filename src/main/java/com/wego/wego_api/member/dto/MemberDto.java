package com.wego.wego_api.member.dto;

import com.wego.wego_api.common.annotation.CustomEmail;
import com.wego.wego_api.member.entity.Member;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MemberDto {
    public record EmailRequest(
            @CustomEmail String email
    ) {}

    public record VerifiedRequest(
            @CustomEmail String email,
            @NotBlank(message = "인증번호를 입력해주세요") @Size(min = 6, max = 6) String code
    ) {}

    public record VerifiedNicknameRequest(
            @NotBlank(message = "닉네임을 입력해주세요") String nickname
    ) {}

    public record SignUpRequest(
            @CustomEmail String email,
            @NotBlank(message = "비밀번호를 입력해주세요") String password,
            @NotBlank(message = "닉네임을 입력해주세요") String nickname,
            String avatar
    ) {}

    public record LoginRequest(
            @CustomEmail String email,
            @NotBlank(message = "비밀번호를 입력해주세요") String password
    ) {}

    public record ReissueRequest(
            @NotBlank(message = "AccessToken을 입력해주세요") String accessToken,
            @NotBlank(message = "RefreshToken을 입력해주세요") String refreshToken
    ) {}

    public record Response(
            String nickname,
            String email,
            String avatar,
            boolean isNewUser
    ) {
        public static MemberDto.Response from(Member member) {
            return new MemberDto.Response(
                    member.getNickname(),
                    member.getEmail(),
                    member.getAvatar(),
                    member.isFirstLogin()
            );
        }
    }
}
