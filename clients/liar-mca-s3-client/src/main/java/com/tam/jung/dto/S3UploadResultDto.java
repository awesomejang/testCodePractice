package com.tam.jung.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class S3UploadResultDto {
    private String url;
    private String s3Key;
    private String originalFileName;
}
