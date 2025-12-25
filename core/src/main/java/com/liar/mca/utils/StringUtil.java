package com.liar.mca.utils;

import java.util.UUID;

public class StringUtil {

    public static String getUniqueString() {
        return String.format("%s_%s", UUID.randomUUID(), System.currentTimeMillis());
    }


    public static boolean hasText(String str) {
        return str != null && !str.trim().isEmpty();
    }
}
