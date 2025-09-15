package com.wego.wego_api.trip.service;

import com.wego.wego_api.common.exception.BusinessException;
import com.wego.wego_api.common.exception.ErrorCode;
import com.wego.wego_api.common.util.security.SecurityUtil;
import com.wego.wego_api.common.util.service.RedisService;
import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.member.repository.MemberRepository;
import com.wego.wego_api.trip.dto.TripRequest;
import com.wego.wego_api.trip.dto.TripResponse;
import com.wego.wego_api.trip.entity.Trip;
import com.wego.wego_api.trip.entity.TripRole;
import com.wego.wego_api.trip.repository.TripMemberRepository;
import com.wego.wego_api.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Transactional
public class TripService {

    private final MemberRepository memberRepository;
    private final TripRepository tripRepository;
    private final RedisService redisService;

    private final String INVITE_TOKEN_PREFIX = "INVITE:";
    private final String INVITE_BASE_URL = "https://wego.kro.kr/invite?token=";
    private final TripMemberRepository tripMemberRepository;


    public TripResponse.TripDetail createTrip(TripRequest.Create request) {
        Long currentMemberId = SecurityUtil.getCurrentMemberId();

        Member member = memberRepository.findById(currentMemberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        Trip trip = request.toEntity();

        trip.addMember(member, TripRole.OWNER);

        return TripResponse.TripDetail.from(tripRepository.save(trip));
    }

    public TripResponse.TripDetail updateTrip(Long tripId, TripRequest.Update request) {
        Long currentMemberId = SecurityUtil.getCurrentMemberId();

        Trip trip = tripRepository.findTripWithMembersById(tripId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        validateTripOwner(trip, currentMemberId);

        trip.update(request.title(), request.startDate(), request.endDate(), request.country());

        return TripResponse.TripDetail.from(trip);
    }

    public void deleteTrip(Long tripId) {
        Long currentMemberId = SecurityUtil.getCurrentMemberId();

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        validateTripOwner(trip, currentMemberId);

        tripRepository.deleteById(tripId);
    }

    @Transactional(readOnly = true)
    public TripResponse.TripDetail getTripDetails(Long tripId) {
        Trip tripWithMembers = tripRepository.findTripWithMembersById(tripId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        return TripResponse.TripDetail.from(tripWithMembers);
    }

    @Transactional(readOnly = true)
    public Page<TripResponse.SimpleTrip> getAllTrips(Pageable pageable) {
        Long currentMemberId = SecurityUtil.getCurrentMemberId();

        Page<Trip> trips = tripRepository.findTripsByMemberId(currentMemberId, pageable);

        return trips.map(TripResponse.SimpleTrip::from);

    }

    public TripResponse.Invitation createInvitation(Long tripId) {
        if (!tripRepository.existsById(tripId)) {
            throw new BusinessException(ErrorCode.TRIP_NOT_FOUND);
        }

        String token = generateInvitationToken();

        redisService.setValues(
                INVITE_TOKEN_PREFIX + token,
                String.valueOf(tripId),
                Duration.ofMillis(600000) // 10분
        );

        String inviteLink = INVITE_BASE_URL + token;

        return new TripResponse.Invitation(inviteLink);
    }

    public TripResponse.TripDetail joinTrip(TripRequest.Join request) {
        Long currentMemberId = SecurityUtil.getCurrentMemberId();

        String token = request.token();

        Long tripId = Long.parseLong(redisService.getValues(INVITE_TOKEN_PREFIX + token)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INVITE_TOKEN)));

        Trip trip = tripRepository.findTripWithMembersById(tripId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));
        Member member = memberRepository.findById(currentMemberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        // 이미 참여했는지 검사
        if (tripMemberRepository.existsByTripAndMember(trip, member)) {
            throw new BusinessException(ErrorCode.ALREADY_JOINED_TRIP);
        }

        trip.addMember(member, TripRole.MEMBER);

        return TripResponse.TripDetail.from(trip);
    }

    private String generateInvitationToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] randomBytes = new byte[16];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private static void validateTripOwner(Trip trip, Long currentMemberId) {
        trip.getMembers().stream()
                .filter(member ->
                        member.getMember().getId().equals(currentMemberId)
                                && member.getRole() == TripRole.OWNER)
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.NO_AUTHORITY_TRIP));
    }
}
