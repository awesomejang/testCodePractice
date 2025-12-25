package com.liar.mca.global.service;

import com.liar.mca.dto.ComFileDto;
import com.liar.mca.exception.RestServerErrorException;
import com.liar.mca.global.dto.FileMetaData;
import com.tam.jung.LiarS3Service;
import com.tam.jung.dto.FileDownloadDto;
import com.tam.jung.dto.S3UploadResultDto;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FileService {
    private final LiarS3Service liarS3Service;

    public List<ComFileDto> uploadS3File(String filePath, MultipartFile[] multipartFiles) {
        List<ComFileDto> resultFileDto = new ArrayList<>();
        try {
            for (MultipartFile multipartFile : multipartFiles) {
                FileMetaData fileMetaData = extractFileInfo(multipartFile);
                S3UploadResultDto s3UploadResultDto = liarS3Service.uploadFile(fileMetaData.getOriginFileName(), fileMetaData.getContentType(), filePath, multipartFile.getBytes());
                resultFileDto.add(
                        ComFileDto.builder()
                                .url(s3UploadResultDto.getUrl())
                                .s3Key(s3UploadResultDto.getS3Key())
                                .fileSize(fileMetaData.getFileSize())
                                .originFileName(fileMetaData.getOriginFileName())
                                .contentType(fileMetaData.getContentType())
                                .fileExtension(fileMetaData.getFileExtension())
                                .build()
                );
            }
        } catch (IOException e) {
            throw new RestServerErrorException("파일 업로드 중 에러가 발생했습니다.", e);
        }

        return resultFileDto;
    }

    // TODO: CORS HEADER 설정 필요
    public void downloadS3File(String filePath, String fileName, HttpServletResponse response) {
        FileDownloadDto fileDownloadData = liarS3Service.getFileDownloadData(filePath, fileName);
        writeFileToResponse(fileDownloadData, response);
    }

    public String getUrl(String s3Key) {
        return liarS3Service.getUrl(s3Key);
    }

    private void writeFileToResponse(FileDownloadDto fileData, HttpServletResponse response) {
        String encodedFileName = URLEncoder.encode(fileData.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        String contentDisposition = String.format("attachment; filename*=UTF-8''%s", encodedFileName);

        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, contentDisposition);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(fileData.getContentType());
        response.setContentLength(Math.toIntExact(fileData.getContentLength()));

        try (OutputStream out = response.getOutputStream();
             InputStream in = fileData.getInputStream()) {
            byte[] buffer = new byte[1024 * 64];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        } catch (IOException e) {
            throw new RestServerErrorException("파일 제공 중 에러가 발생했습니다.", e);
        }
    }

    public FileMetaData extractFileInfo(MultipartFile multipartFile) {
        // 파일 크기
        Long fileSize = multipartFile.getSize();

        // 원본 파일명
        String originFileName = multipartFile.getOriginalFilename();

        // MIME 타입 (Content Type)
        String contentType = multipartFile.getContentType();

        // 파일 확장자 (원본 파일명에서 추출)
        String fileExtension = extractFileExtension(originFileName);

        return FileMetaData.builder()
                .fileSize(fileSize)
                .originFileName(originFileName)
                .contentType(contentType)
                .fileExtension(fileExtension)
                .build();
    }

    private String extractFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return null; // 확장자가 없거나 파일명이 점으로 끝나는 경우
        }

        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }
}