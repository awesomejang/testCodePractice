package com.liar.mca.exception;

import lombok.Getter;

@Getter
public class RestServerErrorException extends RuntimeException {

    public RestServerErrorException(String message) {
        super(message);
    }

    public RestServerErrorException(String message, Throwable cause) {
        super(message, cause);
    }
}
