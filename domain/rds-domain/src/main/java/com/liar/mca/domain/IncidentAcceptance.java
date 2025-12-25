package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseEntity;
import com.liar.mca.enums.incident.AssignedByType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Comment("사건 수락 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "incident_acceptances")
@Entity
public class IncidentAcceptance extends BaseEntity {

    @Comment("사건 정보")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_idx", nullable = false)
    private Incident incident;

    @Comment("조사관 정보")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investigator_idx", nullable = false)
    private Member investigator;

    @Comment("할당된 조사관 회원 정보")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_member_idx", nullable = false)
    private Member assignedByMember;

    @Comment("조사관 수락 여부")
    @Builder.Default
    @Column(name = "investigator_accepted", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean investigatorAccepted = false;

    @Comment("조사관 수락 시간")
    @Column(name = "investigator_accepted_at")
    private LocalDateTime investigatorAcceptedAt;

    @Comment("클라이언트 수락 여부")
    @Builder.Default
    @Column(name = "client_accepted", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean clientAccepted = false;

    @Comment("클라이언트 수락 시간")
    @Column(name = "client_accepted_at")
    private LocalDateTime clientAcceptedAt;

    @Comment("할당 주체")
    @Enumerated(EnumType.STRING)
    @Column(name = "assigned_by", length = 31, nullable = false)
    private AssignedByType assignedBy;

    @Comment("활성 할당 여부")
    @Builder.Default
    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean active = true;

    public void acceptByInvestigator() {
        this.investigatorAccepted = true;
        this.investigatorAcceptedAt = LocalDateTime.now();
    }

    public void acceptByClient() {
        this.clientAccepted = true;
        this.clientAcceptedAt = LocalDateTime.now();
    }

    public void forceAcceptBoth() {
        if (!this.investigatorAccepted) {
            acceptByInvestigator();
        }
        if (!this.clientAccepted) {
            acceptByClient();
        }
    }

    public void AssignFromAdmin(Member admin) {
        this.assignedBy = AssignedByType.ADMIN;
        this.assignedByMember = admin;
    }

    public boolean isBothAccepted() {
        return this.investigatorAccepted && this.clientAccepted;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isSameInvestigator(Member member) {
        return this.investigator != null && this.investigator.equals(member);
    }
}