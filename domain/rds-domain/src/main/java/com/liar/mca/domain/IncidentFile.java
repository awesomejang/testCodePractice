package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseFileEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Comment("사건 등록파일")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "incident_files")
@Entity
public class IncidentFile extends BaseFileEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_idx")
    private Incident incident;

    @Column(name = "is_used", nullable = false, columnDefinition = "boolean")
    private Boolean isUsed;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean DEFAULT false")
    private Boolean isDeleted = false;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime deletedAt;

    public void changeCaseEntity(Incident incidentEntity) {
        this.incident = incidentEntity;
    }

    public void changeIsUsed(Boolean isUsed) {
        this.isUsed = isUsed;
    }

    public void delete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
        this.isUsed = false;
    }
}
