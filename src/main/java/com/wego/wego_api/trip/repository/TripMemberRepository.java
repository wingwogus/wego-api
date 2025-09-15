package com.wego.wego_api.trip.repository;

import com.wego.wego_api.member.entity.Member;
import com.wego.wego_api.trip.entity.Trip;
import com.wego.wego_api.trip.entity.TripMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {

    boolean existsByTripAndMember(Trip trip, Member member);
}
