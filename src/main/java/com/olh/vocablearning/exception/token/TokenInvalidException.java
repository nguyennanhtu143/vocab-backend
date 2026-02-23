package com.olh.vocablearning.exception.token;

import com.olh.vocablearning.exception.base.UnauthorizedException;

public class TokenInvalidException extends UnauthorizedException {
    private static final String DEFAULT_CODE = "TOKEN_INVALID";

    public TokenInvalidException() {
        super(DEFAULT_CODE);
    }

} 