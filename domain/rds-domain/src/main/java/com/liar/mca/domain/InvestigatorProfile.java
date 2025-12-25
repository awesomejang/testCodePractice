package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseEntity;
import com.liar.mca.enums.investigator.InvestigatorStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

@Comment("수사관 프로필 정보")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "investigator_profiles")
@Entity
public class InvestigatorProfile extends BaseEntity {

    @Comment("수사관 회원 정보")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_idx", nullable = false)
    private Member member;

    // 주요 활동장소 컬럼
    @Comment("주요 활동장소")
    @Column(name = "region", columnDefinition = "TEXT")
    private String region;

    // TODO: 할거면 이런식으로 하면 안됨
//    @Comment("평점")
//    @Column(name = "rating", precision = 3, scale = 2, nullable = false)
//    private BigDecimal rating;

    @Column(name = "status", length = 31, nullable = false, columnDefinition = "VARCHAR(31) DEFAULT 'ACTIVE'")
    @Enumerated(EnumType.STRING)
    @Comment("활동 상태")
    private InvestigatorStatus status;

    public void updateRegion(String region) {
        this.region = region;
    }
}
