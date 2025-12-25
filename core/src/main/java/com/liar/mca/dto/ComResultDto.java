package com.liar.mca.dto;

import com.liar.mca.interfaces.IResponseCode;
import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access =  AccessLevel.PRIVATE)
@Builder
public class ComResultDto {
    @Builder.Default
    private int status = 200;
//    private int code = ;
    @Builder.Default
    private String message = "정상 처리 되었습니다.";

    public static ComResultDto success() {
        return ComResultDto.builder()
                .status(200)
                .message("정상 처리 되었습니다.")
                .build();
    }

    public static ComResultDto fail(String message) {
        return ComResultDto.builder()
                .status(500)
                .message(message)
                .build();
    }

    public static ComResultDto fail(String message, int statusCode) {
        return ComResultDto.builder()
                .status(statusCode)
                .message(message)
                .build();
    }

    public static ComResultDto of(IResponseCode code) {
        return ComResultDto.builder()
                .status(code.getHttpStatus())
//                .code(code.getCode())
                .message(code.getMessage())
                .build();
    }
}
