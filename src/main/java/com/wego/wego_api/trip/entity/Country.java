package com.wego.wego_api.trip.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Country {
    JAPAN("JP", "일본"),
    SOUTH_KOREA("KR", "대한민국"),
    UNITED_STATES("US", "미국");

    private final String code;
    private final String koreanName;
}