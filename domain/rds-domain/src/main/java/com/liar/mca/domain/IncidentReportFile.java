package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseFileEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Comment("조사관 보고서 파일")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "incident_reports_files")
@Entity
public class IncidentReportFile extends BaseFileEntity {

    @Comment("조사관 보고서 고유번호")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_report_idx", nullable = false)
    private IncidentReport incidentReport;

    @Column(name = "is_used", nullable = false, columnDefinition = "boolean")
    private Boolean isUsed;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean DEFAULT false")
    private Boolean isDeleted = false;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime deletedAt;

    public void delete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
        this.isUsed = false;
    }

    public void assignToReport(IncidentReport incidentReport) {
        this.incidentReport = incidentReport;
        this.isUsed = true;
    }
}
