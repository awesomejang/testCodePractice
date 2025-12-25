package com.liar.mca.dto;

//import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

//@Schema(description = "공통 응답 DTO")
@Getter
@Builder
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@AllArgsConstructor(access =  lombok.AccessLevel.PROTECTED)
public class ComResponseDto<T> {

//    @Schema(description = "응답 결과 정보")
    private ComResultDto result;

//    @Schema(description = "응답 데이터")
    private T body;

    public static <T> ComResponseDto<T> success(T body) {
        return ComResponseDto.<T>builder()
                .result(ComResultDto.success())
                .body(body)
                .build();
    }

    public static <T> ComResponseDto<T> success() {
        return ComResponseDto.<T>builder()
                .result(ComResultDto.success())
                .body(null)
                .build();
    }

    public static <T> ComResponseDto<T> fail(String errorMessage) {
        return ComResponseDto.<T>builder()
                .result(ComResultDto.fail(errorMessage))
                .body(null)
                .build();
    }

    public static <T> ComResponseDto<T> of(ComResultDto result, T body) {
        return ComResponseDto.<T>builder()
                .result(result)
                .body(body)
                .build();
    }
}