package com.liar.mca.enums.report;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;

@Getter
public enum InvestigationReportType {
    PROGRESS("중간 보고서"),
    FINAL("최종 보고서");

    private final String description;

    InvestigationReportType(String description) {
        this.description = description;
    }

    @JsonCreator
    public static InvestigationReportType from(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        for (InvestigationReportType type : InvestigationReportType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}
