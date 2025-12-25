package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseEntity;
import com.liar.mca.enums.report.InvestigationReportType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Comment("조사관 보고서")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "incident_reports")
@Entity
public class IncidentReport extends BaseEntity {

    @Comment("사건 고유번호")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_idx")
    private Incident incident;

    @Comment("조사관 회원 고유번호")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investigator_idx")
    private Member investigator;

    @Comment("보고서 타입")
    @Column(name = "report_type", nullable = false, length = 31, columnDefinition = "VARCHAR(31)")
    @Enumerated(EnumType.STRING)
    private InvestigationReportType reportType;

    @Comment("제목")
    @Column(name = "title", length = 1000, nullable = false, columnDefinition = "VARCHAR(1000)")
    private String title;

    @Comment("본문")
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean DEFAULT false")
    private Boolean isDeleted = false;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime deletedAt;

    public void updateReport(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public void delete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
    }
}
