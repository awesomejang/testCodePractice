package com.liar.mca.enums.member;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public enum MemberRoleType {
    ADMIN("ROLE_ADMIN", 99, "관리자"),
    INVESTIGATOR("ROLE_INVESTIGATOR", 3, "조사관"),
    CLIENT("ROLE_CLIENT", 1, "의뢰인");

    private final String roleName;
    private final int level;
    private final String description;

    MemberRoleType(String roleName, int level, String description) {
        this.level = level;
        this.roleName = roleName;
        this.description = description;
    }

    public static String buildHierarchy() {
        List<String> hierarchyRules = new ArrayList<>();

        // ADMIN은 모든 하위 권한을 가짐
        hierarchyRules.add(ADMIN.getRoleName() + " > " + INVESTIGATOR.getRoleName());
        hierarchyRules.add(ADMIN.getRoleName() + " > " + CLIENT.getRoleName());

        // INVESTIGATOR와 CLIENT는 독립적인 권한

        return String.join("\n", hierarchyRules);
    }
}
