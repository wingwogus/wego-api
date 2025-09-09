package com.wego.wego_api.member.controller;

import com.wego.wego_api.common.util.ApiResponse;
import com.wego.wego_api.common.util.jwt.JwtToken;
import com.wego.wego_api.member.dto.MemberDto;
import com.wego.wego_api.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtToken>> login(@Valid @RequestBody MemberDto.LoginRequest loginRequestDto) {
        JwtToken response = authService.login(loginRequestDto);
        return ResponseEntity.ok(ApiResponse.success("로그인 성공", response));
    }

    @PostMapping("/reissue")
    public ResponseEntity<ApiResponse<JwtToken>> reissue(@Valid @RequestBody MemberDto.ReissueRequest request) {
        JwtToken newToken = authService.reissue(request);
        return ResponseEntity.ok(ApiResponse.success("RefreshToken 재발급 성공", newToken));
    }

    @PostMapping("/send-email")
    public ResponseEntity<ApiResponse<Void>> sendMessage(@Valid @RequestBody MemberDto.EmailRequest emailRequestDto) {
        authService.sendCodeToEmail(emailRequestDto.email());
        return ResponseEntity.ok(ApiResponse.success("이메일 전송에 성공하였습니다", null));
    }

    @PostMapping("/verification")
    public ResponseEntity<ApiResponse<Void>> verification(@Valid @RequestBody MemberDto.VerifiedRequest verifiedRequestDto) {
        authService.verifiedCode(verifiedRequestDto);
        return ResponseEntity.ok(ApiResponse.success("코드 인증에 성공하였습니다.", null));
    }

    @PostMapping("/verification-nickname")
    public ResponseEntity<ApiResponse<Void>> verificationNickname(@Valid @RequestBody MemberDto.VerifiedNicknameRequest verifiedRequestDto) {
        authService.checkDuplicatedNickname(verifiedRequestDto);
        return ResponseEntity.ok(ApiResponse.success("사용 가능한 닉네임입니다!", null));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@Valid @RequestBody MemberDto.SignUpRequest signUpRequest) {
        authService.signUp(signUpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("회원가입에 성공하였습니다", null));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal UserDetails userDetails) {
        authService.logout(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("로그아웃 성공", null));
    }

    @GetMapping("/info")
    public ResponseEntity<ApiResponse<MemberDto.Response>> getMemberInfo() {
        return ResponseEntity.ok(ApiResponse.success(authService.getMemberInfo()));
    }
}