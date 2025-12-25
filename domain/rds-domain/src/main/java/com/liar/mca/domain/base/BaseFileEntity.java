package com.liar.mca.domain.base;

import com.liar.mca.dto.ComFileDto;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.Comment;

@MappedSuperclass
@Getter
public abstract class BaseFileEntity extends BaseEntity {
    @Column(name = "s3_key", nullable = false)
    @Comment("AWS S3 Key")
    private String s3Key;

    @Column(name = "file_size", nullable = false)
    @Comment("파일 크기")
    private Long fileSize;

    @Column(name = "file_extension", length = 31)
    @Comment("파일 확장자")
    private String fileExtension;

    @Column(name = "content_type", length = 127, nullable = false)
    @Comment("파일 MIME 타입")
    private String contentType;

    @Column(name = "origin_file_name", length = 2047, nullable = false)
    @Comment("원본 파일명")
    private String originFileName;

    public void fromFileDto(ComFileDto fileDto) {
        s3Key = fileDto.getS3Key();
        fileSize = fileDto.getFileSize();
        fileExtension = fileDto.getFileExtension();
        contentType = fileDto.getContentType();
        originFileName = fileDto.getOriginFileName();
    }
}
