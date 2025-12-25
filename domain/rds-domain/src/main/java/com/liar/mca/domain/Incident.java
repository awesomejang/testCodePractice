package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseEntity;
import com.liar.mca.enums.incident.IncidentStatusType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Getter
@Comment("사건 관리")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "incidents")
@Entity
public class Incident extends BaseEntity {
    @Column(name = "title", length = 1000, nullable = false, columnDefinition = "VARCHAR(1000)")
    private String title;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 31, nullable = false)
    private IncidentStatusType status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_idx", nullable = false, columnDefinition = "BIGINT")
    private Member client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investigator_idx", columnDefinition = "BIGINT")
    private Member investigator;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean deleted = false;

    @Column(name = "deleted_at", columnDefinition = "DATETIME")
    private LocalDateTime deletedAt;

    public boolean isSameClient(Member member) {
        return this.client != null && this.client.equals(member);
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    public void changeContent(String content) {
        this.content = content;
    }

    public void delete() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
    }

    public void assignInvestigator(Member investigator) {
        this.investigator = investigator;
    }

    public void removeInvestigator() {
        this.investigator = null;
    }

    public void changeStatus(IncidentStatusType status) {
        this.status = status;
    }

    public boolean isSameInvestigator(Member member) {
        return this.investigator != null && this.investigator.equals(member);
    }
}
