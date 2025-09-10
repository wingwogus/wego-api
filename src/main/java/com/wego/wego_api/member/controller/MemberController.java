package com.wego.wego_api.member.controller;

import com.wego.wego_api.common.util.ApiResponse;
import com.wego.wego_api.member.dto.MemberDto;
import com.wego.wego_api.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MemberDto.Response>> getMyInfo() {
        return ResponseEntity.ok(ApiResponse.success(memberService.getMemberInfo()));
    }
}
