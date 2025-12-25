package com.liar.mca.enums.member;

import lombok.Getter;

@Getter
public enum MemberStatusType {
    ACTIVE("활성"),
    INACTIVE("정지"),
//    QUIT("탈퇴");
    ;

    private final String description;

    MemberStatusType(String description) {
        this.description = description;
    }
}
