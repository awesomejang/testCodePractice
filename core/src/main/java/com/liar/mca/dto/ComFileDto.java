package com.liar.mca.dto;

import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access =  AccessLevel.PRIVATE)
@Builder
public class ComFileDto {
    private Long idx;
    private String url;
    private String s3Key;
    private Long fileSize;
    private String fileExtension;
    private String contentType;
    private String originFileName;
}
