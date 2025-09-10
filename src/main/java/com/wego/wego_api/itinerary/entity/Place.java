package com.wego.wego_api.itinerary.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "place_id")
    private Long id;

    private String externalPlaceId;

    private String name;

    private String address;

    @Column(precision = 10, scale = 7)
    private long latitude;

    @Column(precision = 10, scale = 7)
    private long longitude;
}