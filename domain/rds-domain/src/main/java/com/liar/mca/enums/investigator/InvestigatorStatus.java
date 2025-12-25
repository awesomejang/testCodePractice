package com.liar.mca.enums.investigator;

import lombok.Getter;

@Getter
public enum InvestigatorStatus {
    ACTIVE("활성"),
    INACTIVE("비활성"),
//    DELETED("삭제")
    ;

    private final String description;

    InvestigatorStatus(String description) {
        this.description = description;
    }
}
