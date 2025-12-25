package com.liar.mca.global.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "페이징 응답 DTO")
@Getter
public class PageResponseDto<T> {
    @Schema(description = "총 페이지 수", example = "10")
    private final Integer totalPage;

    @Schema(description = "총 데이터 수", example = "100")
    private final Long totalCount;

    @Schema(description = "현재 페이지 (1부터 시작)", example = "1")
    private final Integer currentPage;

    @Schema(description = "페이지 크기", example = "20")
    private final Integer size;

    @Schema(description = "데이터 목록")
    private final List<T> content;

    public PageResponseDto(Page<T> page) {
        this.totalPage = page.getTotalPages();
        this.totalCount = page.getTotalElements();
        this.currentPage = page.getNumber() + 1;
        this.size = page.getSize();
        this.content = page.getContent();
    }
}
