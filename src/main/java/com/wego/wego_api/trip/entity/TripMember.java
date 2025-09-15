package com.wego.wego_api.trip.entity;

import com.wego.wego_api.community.entity.CommunityPost;
import com.wego.wego_api.expense.entity.Expense;
import com.wego.wego_api.expense.entity.ExpenseAssignment;
import com.wego.wego_api.member.entity.Member;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class TripMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trip_member_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = true)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    private String guestNickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripRole role;

    @OneToMany(mappedBy = "payer", cascade = CascadeType.ALL)
    private List<Expense> paidExpenses = new ArrayList<>();

    @OneToMany(mappedBy = "tripMember", cascade = CascadeType.ALL)
    private List<ExpenseAssignment> assignments = new ArrayList<>();

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<CommunityPost> communityPosts = new ArrayList<>();
}