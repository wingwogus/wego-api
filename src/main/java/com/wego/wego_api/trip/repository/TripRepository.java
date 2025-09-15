package com.wego.wego_api.trip.repository;

import com.wego.wego_api.trip.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip,Long> {

    @Query("""
            SELECT t
            FROM Trip t
            JOIN t.members tm
            WHERE tm.member.id = :memberId
            """)
    Page<Trip> findTripsByMemberId(@Param("memberId") Long memberId, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Trip t " +
            "JOIN FETCH t.members m " +
            "JOIN FETCH m.member " +
            "WHERE t.id = :tripId")
    Optional<Trip> findTripWithMembersById(@Param("tripId") Long tripId);

}