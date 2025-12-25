package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseFileEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Comment("수사관 프로필 파일")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "investigator_profiles_files")
@Entity
public class InvestigatorProfileFile extends BaseFileEntity {

    @Comment("수사관 프로필 고유번호")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investigator_profile_idx")
    private InvestigatorProfile investigatorProfile;

    @Builder.Default
    @Column(name = "is_used", nullable = false, columnDefinition = "boolean")
    private Boolean isUsed = false;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean DEFAULT false")
    private Boolean isDeleted = false;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime deletedAt;

    public void assignToProfile(InvestigatorProfile investigatorProfile) {
        this.investigatorProfile = investigatorProfile;
        this.isUsed = true;
    }

    public void delete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
    }

    public void unassignFromProfile() {
        this.investigatorProfile = null;
        this.isUsed = false;
    }
}
