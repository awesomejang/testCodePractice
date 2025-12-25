package com.liar.mca.enums.incident;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;

@Getter
public enum IncidentStatusType {
    PENDING("대기"),
    ASSIGNED("조사관 지정됨"),
    INVESTIGATOR_ACCEPTED("조사관 수락"),
    BOTH_ACCEPTED("양쪽 수락 완료"),
    IN_PROGRESS("조사 진행 중"),
    COMPLETED("종료/보고 완료"),
    CANCELED("진행취소");

    private final String description;

    IncidentStatusType(String description) {
        this.description = description;
    }

    @JsonCreator
    public static IncidentStatusType from(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        for (IncidentStatusType type : IncidentStatusType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
    
}
