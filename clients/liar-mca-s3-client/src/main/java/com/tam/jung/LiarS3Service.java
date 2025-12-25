package com.tam.jung;

import com.liar.mca.exception.RestServerErrorException;
import com.liar.mca.utils.FIleUtil;
import com.liar.mca.utils.StringUtil;
import com.tam.jung.dto.FileDownloadDto;
import com.tam.jung.dto.S3UploadResultDto;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.utils.StringUtils;

@Slf4j
@Getter
public class LiarS3Service {
    private final LiarS3Config liarS3Config;
    private final S3Client s3Client;

    public LiarS3Service(LiarS3Config liarS3Config) {
        this.liarS3Config = liarS3Config;
        s3Client = createS3Client();
    }

    private S3Client createS3Client() {
        return S3Client.builder()
                .region(Region.of(liarS3Config.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(
                        liarS3Config.getAccessKey(), liarS3Config.getSecretKey())))
                .build();
    }

    public S3UploadResultDto uploadFile(String originalFileName, String contentType, String keyPath, byte[] fileData) {
        String extension = FIleUtil.getFileExtension(originalFileName);
        String s3Key = String.format("%s%s%s%s", getKeyPath(liarS3Config.getRootKeyPath()), getKeyPath(keyPath), StringUtil.getUniqueString(), extension);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(liarS3Config.getBucket())
                .key(s3Key)
                .contentType(contentType)
                .build();

        try {
            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(fileData));
        } catch (UnsupportedOperationException e) {
            throw new RestServerErrorException("S3 파일 업로드에 실패했습니다.", e);
        }

        return S3UploadResultDto.builder()
                .url(getUrl(s3Key))
                .s3Key(s3Key)
                .originalFileName(originalFileName)
                .build();
    }

    public FileDownloadDto getFileDownloadData(String filePath, String fileName) {
        ResponseInputStream<GetObjectResponse> fileBuffer = getFileBuffer(filePath);
        GetObjectResponse fileObjectResponse = fileBuffer.response();

        return FileDownloadDto.builder()
                .inputStream(fileBuffer)
                .fileName(fileName)
                .contentType(fileObjectResponse.contentType())
                .contentLength(fileObjectResponse.contentLength())
                .build();
    }

    public ResponseInputStream<GetObjectResponse> getFileBuffer(String s3Key) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(liarS3Config.getBucket())
                .key(s3Key)
                .build();
        try {
            return s3Client.getObject(getObjectRequest);
        } catch (Exception e) {
            throw new RestServerErrorException("파일 다운로드에 실패했습니다.", e);
        }
    }

    public String getUrl(String s3Key) {
        if (!StringUtil.hasText(s3Key)) {
            return "";
        }
        return String.format("%s/%s", liarS3Config.getCdn(), s3Key);
    }

    private String getKeyPath(String keyPath) {
        if (StringUtils.isBlank(keyPath)) {
            return "";
        }
        return keyPath.endsWith("/") ? keyPath : keyPath + "/";
    }
}
