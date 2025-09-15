package com.wego.wego_api.trip.dto;

import com.wego.wego_api.trip.entity.Country;
import com.wego.wego_api.trip.entity.Trip;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class TripRequest {
    private TripRequest() {}

    public record Create(
            @NotBlank(message = "여행 제목은 필수입니다.")
            String title,

            @NotNull(message = "여행 시작일은 필수입니다.")
            LocalDate startDate,

            @NotNull(message = "여행 종료일은 필수입니다.")
            LocalDate endDate,

            @NotNull(message = "여행 국가는 필수입니다.")
            Country country
    ) {
        public Trip toEntity() {
            return Trip.builder()
                    .title(title)
                    .startDate(startDate)
                    .endDate(endDate)
                    .country(country)
                    .build();
        }

        @AssertTrue(message = "여행 시작일은 종료일보다 이전이거나 같아야 합니다.")
        private boolean isDatesValid() {
            if (startDate == null || endDate == null) {
                return true;
            }
            return !startDate.isAfter(endDate);
        }
    }

    public record Update(
            @NotBlank(message = "여행 제목은 필수입니다.")
            String title,

            @NotNull(message = "여행 시작일은 필수입니다.")
            LocalDate startDate,

            @NotNull(message = "여행 종료일은 필수입니다.")
            LocalDate endDate,

            @NotNull(message = "여행 국가는 필수입니다.")
            Country country
    ) {
        @AssertTrue(message = "여행 시작일은 종료일보다 이전이거나 같아야 합니다.")
        private boolean isDatesValid() {
            if (startDate == null || endDate == null) {
                return true;
            }
            return !startDate.isAfter(endDate);
        }
    }

    public record Join(
            @NotBlank(message = "초대 토큰은 필수입니다.")
            String token
    ) {}
}