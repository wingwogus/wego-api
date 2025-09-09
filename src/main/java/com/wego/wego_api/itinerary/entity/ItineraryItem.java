package com.wego.wego_api.itinerary.entity;

import com.wego.wego_api.common.util.BaseTimeEntity;
import com.wego.wego_api.community.entity.CommunityPost;
import com.wego.wego_api.expense.entity.Expense;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItineraryItem extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Place place;

    @Column(name = "item_order")
    private int order;

    @Lob
    private String memo;

    @OneToMany(mappedBy = "itineraryItem", cascade = CascadeType.ALL)
    private List<Expense> expenses = new ArrayList<>();

    @OneToMany(mappedBy = "itineraryItem", cascade = CascadeType.ALL)
    private List<CommunityPost> communityPosts = new ArrayList<>();
}