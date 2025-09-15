package com.wego.wego_api.trip.dto;

import com.wego.wego_api.trip.entity.Trip;
import com.wego.wego_api.trip.entity.TripMember;
import com.wego.wego_api.trip.entity.TripRole;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public final class TripResponse {
    private TripResponse() {}

    public record Invitation(
            String inviteLink
    ) {}

    public record SimpleTrip(
            Long tripId,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            String country,
            int memberCount
    ) {
        public static SimpleTrip from(Trip trip) {
            return new SimpleTrip(
                    trip.getId(),
                    trip.getTitle(),
                    trip.getStartDate(),
                    trip.getEndDate(),
                    trip.getCountry().getKoreanName(),
                    trip.getMembers().size()
            );
        }
    }

    public record TripDetail(
            Long tripId,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            String country,
            List<MemberInfo> members
    ) {
        public static TripDetail from(Trip trip) {
            return new TripDetail(
                    trip.getId(),
                    trip.getTitle(),
                    trip.getStartDate(),
                    trip.getEndDate(),
                    trip.getCountry().getKoreanName(),
                    trip.getMembers().stream().map(MemberInfo::from).collect(Collectors.toList())
            );
        }
    }

    public record MemberInfo(
            Long memberId,
            String nickname,
            TripRole role
    ) {
        public static MemberInfo from(TripMember tripMember) {
            String displayName = (tripMember.getMember() != null)
                    ? tripMember.getMember().getNickname()
                    : (tripMember.getGuestNickname() != null ? tripMember.getGuestNickname() : "게스트");

            Long memberId = (tripMember.getMember() != null) ? tripMember.getMember().getId() : null;

            return new MemberInfo(
                    memberId,
                    displayName,
                    tripMember.getRole()
            );
        }
    }
}