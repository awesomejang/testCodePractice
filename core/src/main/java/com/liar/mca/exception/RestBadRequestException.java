package com.liar.mca.exception;

import lombok.Getter;

@Getter
public class RestBadRequestException extends RuntimeException {

    private final String message;

    public RestBadRequestException(String message) {
        super(message);
        this.message = message;
    }
}
