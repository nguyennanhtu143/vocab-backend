package com.olh.vocablearning.exception.user;

import com.olh.vocablearning.exception.base.UnauthorizedException;

public class UserNotActiveException extends UnauthorizedException {
    private static final String DEFAULT_CODE = "USER_NOT_ACTIVE";

    public UserNotActiveException() {
        super(DEFAULT_CODE);
    }

} 