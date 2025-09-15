package com.wego.wego_api.trip.entity;

import com.wego.wego_api.common.util.BaseTimeEntity;
import com.wego.wego_api.expense.entity.Expense;
import com.wego.wego_api.itinerary.entity.Category;
import com.wego.wego_api.itinerary.entity.WishlistItem;
import com.wego.wego_api.member.entity.Member;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Trip extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trip_id")
    private Long id;

    private String title;
    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private Country country;

    @Builder.Default
    @BatchSize(size = 10)
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripMember> members = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Category> categories = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Expense> expenses = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripReview> reviews = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WishlistItem> wishlistItems = new ArrayList<>();

    //== 비즈니스 로직 ==//
    public void update(String title, LocalDate startDate, LocalDate endDate, Country country) {
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.country = country;
    }

    //== 연관관계 편의 메소드 ==//
    public void addMember(Member member, TripRole role) {
        TripMember tripMember = TripMember.builder()
                .member(member)
                .trip(this)
                .role(role)
                .build();

        this.members.add(tripMember);
        member.getTripMembers().add(tripMember);
    }
}