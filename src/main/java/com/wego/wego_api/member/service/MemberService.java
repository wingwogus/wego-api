package com.wego.wego_api.member.service;

import com.wego.wego_api.common.exception.BusinessException;
import com.wego.wego_api.common.exception.ErrorCode;
import com.wego.wego_api.common.util.security.SecurityUtil;
import com.wego.wego_api.member.dto.MemberDto;
import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberDto.Response getMemberInfo() {
        Member member = memberRepository.findById(SecurityUtil.getCurrentMemberId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        MemberDto.Response responseDto = MemberDto.Response.from(member);

        if (member.isFirstLogin()) {
            member.setFirstLogin(false); // Member 엔티티에 @Setter 추가 필요
        }

        return responseDto;
    }
}
