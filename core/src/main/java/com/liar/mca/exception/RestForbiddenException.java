package com.liar.mca.exception;

import lombok.Getter;

@Getter
public class RestForbiddenException extends RuntimeException {

    private final String message;

    public RestForbiddenException(String message) {
        super(message);
        this.message = message;
    }
}