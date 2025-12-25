package com.liar.mca.global.dto;

import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class FileMetaData {
    private Long fileSize;
    // 원본 파일명
    private String originFileName;
    // MIME 타입 (Content Type)
    private String contentType;
    // 파일 확장자 (원본 파일명에서 추출)
    private String fileExtension;
}
