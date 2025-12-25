package com.liar.mca.enums;

import lombok.Getter;

@Getter
public enum S3FIlePathType {
    CASE_FILE("case-file/"),
    INVESTIGATOR_PROFILE_FILE("investigator-profile/"),
    ;

    private final String path;

    S3FIlePathType(String path) {
        this.path = path;
    }
}
