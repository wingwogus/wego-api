# WeGo (위고)

### ✈️ Plan Together, Settle Smarter.

**WeGo**는 그룹 여행의 모든 복잡함을 해결하기 위해 탄생한 올인원 여행 협업 플랫폼입니다. 흩어져 있는 의견, 비효율적인 동선 계획, 여행 후의 껄끄러운 정산 과정까지, WeGo는 이 모든 과정을 하나의 즐거운 경험으로 전환합니다.

-----

## ✨ 주요 기능 (Core Features)

### 1\. 스마트 여행 플래너

  * **인터랙티브 지도 UI**: 지도 위에서 직접 장소를 검색하고 위시리스트에 담아, 타임라인으로 드래그 앤 드롭하여 직관적으로 일정을 계획합니다.
  * **사용자 정의 카테고리**: '오전 카페투어', '쇼핑 타임' 등 우리 그룹만의 스타일로 하루의 일정을 자유롭게 구성할 수 있습니다.
  * **자동 동선 시각화**: 타임라인에 등록된 순서에 따라 지도 위에 최적의 동선이 자동으로 그려져 효율적인 계획을 돕습니다.
  * **일정별 메모**: "이 식당에서는 꼭 비밀 메뉴 시키기\!" 와 같이 각 일정에 대한 중요한 메모를 기록하고 공유합니다.
  * **AI 계획 평가**: 완성된 계획을 Gemini AI가 검토하여, 동선, 현실성, 주변 추천 장소 등 유용한 피드백을 제공합니다.

### 2\. 상세 비용 정산

  * **멤버 중심 정산**: 각 참여자별로 자신이 소비한 품목을 직접 선택하여 배분하는 정확한 정산 방식을 제공합니다.
  * **자동 계산**: 여러 명이 함께 소비한 품목은 자동으로 1/N 계산되며, 간편 1/N 정산 기능도 지원합니다.
  * **가상 참여자**: 회원가입하지 않은 친구도 '가상 참여자'로 추가하여 정산에 포함시킬 수 있습니다.
  * **일별/전체 정산**: 각 날짜별 중간 정산 현황과, 여행 전체의 채무 관계를 최소화한 최종 정산 결과를 한눈에 확인할 수 있습니다.

### 3\. 예약 대행 커뮤니티

  * 예약이 어려운 현지 식당이나 액티비티를 다른 사용자에게 요청하고, 도움을 받을 수 있는 마켓플레이스형 커뮤니티입니다.

-----

## 🛠️ 기술 스택 (Tech Stack)

| 구분 | 기술 |
| :--- | :--- |
| **Backend** | `Java 17 (LTS)`, `Spring Boot 3.x`, `Spring Security (JWT + OAuth2)`, `JPA/Hibernate` |
| **Database** | `MySQL` |
| **Frontend** | `React` |
| **Infra** | `AWS` / `GCP`, `Docker` |

-----

## 🏗️ 아키텍처 (Architecture)

### 백엔드 패키지 구조

기능별 응집도를 극대화하고 도메인 간 결합도를 낮추기 위해 **도메인형 계층 구조**를 채택했습니다.

```
com.wego
├── common              // 🧰 전역 설정, 예외 처리, 공통 유틸리티
├── user                // 👤 사용자 도메인
│   ├── controller
│   ├── service
│   ├── repository
│   ├── entity
│   └── dto
├── trip                // ✈️ 여행 스페이스 도메인
├── itinerary           // 🗺️ 일정 계획 도메인
├── expense             // 💰 비용 정산 도메인
└── community           // 🤝 예약 대행 커뮤니티 도메인
```

### 데이터베이스 스키마 (ERD)

```mermaid
erDiagram
    Member { Long memberId PK, String email, String nickname, Enum provider, boolean isFirstLogin }
    Trip { Long tripId PK, String title, Enum country }
    TripMember { Long tripMemberId PK, Long memberId FK, Long tripId FK, String guestNickname, Enum tripRole }
    Category { Long categoryId PK, Long tripId FK, String name }
    Place { Long placeId PK, String name, String address }
    WishlistItem { Long wishlistItemId PK, Long tripId FK, Long placeId FK, Long adderId FK }
    ItineraryItem { Long itemId PK, Long categoryId FK, Long placeId FK, String memo }
    Expense { Long expenseId PK, Long itemId FK, Long payerId FK }
    ExpenseItem { Long expenseItemId PK, Long expenseId FK, String name }
    ExpenseAssignment { Long assignmentId PK, Long expenseItemId FK, Long tripMemberId FK }
    CommunityPost { Long postId PK, Long itemId FK, Long authorId FK }
    CommunityOffer { Long offerId PK, Long postId FK, Long providerId FK }
    TripReview { Long reviewId PK, Long tripId FK }
    Notification { Long notificationId PK, Long recipientId FK }

    Member ||--|{ TripMember : is_a
    Trip ||--|{ TripMember : has
    Trip ||--|{ WishlistItem : has
    Place ||--|{ WishlistItem : is
    TripMember ||--|{ WishlistItem : adds
    Trip ||--|{ Category : has
    Category ||--|{ ItineraryItem : has
    Place ||--o{ ItineraryItem : references
    ItineraryItem ||--o{ Expense : relates_to
    TripMember ||--o{ Expense : pays_for
    Expense ||--|{ ExpenseItem : has
    ExpenseItem }|--|{ ExpenseAssignment : is_assigned_to
    TripMember }|--|{ ExpenseAssignment : consumes
    ItineraryItem ||--o{ CommunityPost : has_request_for
    TripMember ||--|{ CommunityPost : authors
    CommunityPost ||--|{ CommunityOffer : has
    Member ||--|{ CommunityOffer : provides
    Trip ||--o{ TripReview : has
    Member ||--|{ Notification : receives
```

-----

## 🏃시작하기 (Getting Started)

```bash
# 1. 프로젝트 클론
$ git clone https://github.com/your-repo/wego-api.git

# 2. 프로젝트 디렉토리로 이동
$ cd wego-api

# 3. Gradle 빌드
$ ./gradlew build

# 4. 애플리케이션 실행
$ java -jar build/libs/wego-api-0.0.1-SNAPSHOT.jar
```
