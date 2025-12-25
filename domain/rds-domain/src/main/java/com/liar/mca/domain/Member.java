package com.liar.mca.domain;

import com.liar.mca.domain.base.BaseEntity;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.member.MemberStatusType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Table(name = "members")
@Entity
public class Member extends BaseEntity {
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "status", nullable = false, length = 31, columnDefinition = "VARCHAR(31) DEFAULT 'ACTIVE'")
    @Enumerated(EnumType.STRING)
    private MemberStatusType status;

    @Enumerated(EnumType.STRING)
    private MemberRoleType role;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean deleted = false;

    @Column(name = "deleted_at", columnDefinition = "DATETIME")
    private LocalDateTime deletedAt;

    public boolean isAdmin() {
        return this.role == MemberRoleType.ADMIN && !this.deleted;
    }

    public void updateName(String name) {
        this.name = name;
    }

    public void updateStatus(MemberStatusType status) {
        this.status = status;
    }

    public boolean isActive() {
        return this.status == MemberStatusType.ACTIVE;
    }

    public void delete() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
    }
}
