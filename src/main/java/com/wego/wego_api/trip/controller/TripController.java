package com.wego.wego_api.trip.controller;

import com.wego.wego_api.common.util.ApiResponse;
import com.wego.wego_api.trip.dto.TripRequest;
import com.wego.wego_api.trip.dto.TripResponse;
import com.wego.wego_api.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips")
public class TripController {

    private final TripService tripService;

    /**
     * 새 여행 생성
     */
    @PostMapping
    public ResponseEntity<?> createTrip(@Valid @RequestBody TripRequest.Create request) {
        TripResponse.TripDetail response = tripService.createTrip(request);
        return ResponseEntity.ok(ApiResponse.success("여행 생성 성공", response));
    }

    /**
     * 내 여행 목록 조회 (페이징)
     */
    @GetMapping
    public ResponseEntity<?> getAllTrips(
            @PageableDefault(size = 10, sort = "startDate", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<TripResponse.SimpleTrip> response = tripService.getAllTrips(pageable);
        return ResponseEntity.ok(ApiResponse.success("여행 목록 조회 성공", response));
    }

    /**
     * 특정 여행 상세 조회
     */
    @GetMapping("/{tripId}")
    public ResponseEntity<?> getTripDetails(@PathVariable Long tripId) {
        TripResponse.TripDetail response = tripService.getTripDetails(tripId);
        return ResponseEntity.ok(ApiResponse.success("특정 여행 조회 성공", response));
    }

    /**
     * 특정 여행 정보 수정
     */
    @PatchMapping("/{tripId}")
    public ResponseEntity<?> updateTrip(@PathVariable Long tripId,
                                                              @Valid @RequestBody TripRequest.Update request) {
        TripResponse.TripDetail response = tripService.updateTrip(tripId, request);
        return ResponseEntity.ok(ApiResponse.success("여행 수정 성공", response));
    }

    /**
     * 특정 여행 삭제
     */
    @DeleteMapping("/{tripId}")
    public ResponseEntity<?> deleteTrip(@PathVariable Long tripId) {
        tripService.deleteTrip(tripId);
        return ResponseEntity.ok(ApiResponse.success("여행 삭제 성공"));
    }

    /**
     * 초대 링크 생성
     */
    @PostMapping("/{tripId}/invite")
    public ResponseEntity<?> createInvitation(@PathVariable Long tripId) {
        TripResponse.Invitation response = tripService.createInvitation(tripId);
        return ResponseEntity.ok(ApiResponse.success("초대 링크 생성 성공", response));
    }

    /**
     * 초대 수락 및 여행 참여
     */
    @PostMapping("/join")
    public ResponseEntity<?> joinTrip(@Valid @RequestBody TripRequest.Join request) {
        TripResponse.TripDetail response = tripService.joinTrip(request);
        return ResponseEntity.ok(ApiResponse.success("여행 참여 성공", response));
    }
}
