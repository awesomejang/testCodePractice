package com.liar.mca.enums.incident;

import lombok.Getter;

@Getter
public enum AssignedByType {
    CLIENT("클라이언트"),
    ADMIN("관리자");

    private final String description;

    AssignedByType(String description) {
        this.description = description;
    }
}