package com.liar.mca.global.error;

import com.liar.mca.interfaces.IResponseCode;
import lombok.Getter;

@Getter
public enum ResponseCode implements IResponseCode {
    BAD_REQUEST(400, 40000001, "잘못된 요청입니다."),
    FORBIDDEN(403, 40300001, "이 페이지를 볼 수 있는 권한이 없습니다."),
    INTERNAL_SERVER_ERROR(500, 50000001, "서버에 오류가 발생했습니다. 잠시 후 다시 시도해주세요."),
    ;

    private final int httpStatus;
    private final int code;
    private final String message;

    ResponseCode(int httpStatus, int code, String message) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.message = message;
    }
}
