package com.tam.jung.dto;

import lombok.Builder;
import lombok.Getter;

import java.io.InputStream;

@Getter
@Builder
public class FileDownloadDto {
    private final InputStream inputStream;
    private final String fileName;
    private final String contentType;
    private final long contentLength;
}
