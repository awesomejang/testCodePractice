package com.liar.mca.global.security;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TokenPair {
    private final String accessToken;
    private final String refreshToken;
}