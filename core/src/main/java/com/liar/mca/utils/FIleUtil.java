package com.liar.mca.utils;

import com.liar.mca.exception.RestBadRequestException;

public class FIleUtil {
    public static String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            throw new RestBadRequestException("알 수 없는 확장자 입니다.");
        }
        return fileName.substring(dotIndex);
    }



}
