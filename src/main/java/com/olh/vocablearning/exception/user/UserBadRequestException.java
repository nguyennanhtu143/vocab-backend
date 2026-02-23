package com.olh.vocablearning.exception.user;

import com.olh.vocablearning.exception.base.BadRequestException;

public class UserBadRequestException extends BadRequestException {
    public UserBadRequestException() {
        super("com.olh.vocablearning.exception.user.UserBadRequestException");
    }

    public UserBadRequestException(String message) {
        super("com.olh.vocablearning.exception.user.UserBadRequestException");
        this.addParam("message", message);
    }

    public UserBadRequestException(String field, String value) {
        super("com.olh.vocablearning.exception.user.UserBadRequestException");
        this.addParam("field", field);
        this.addParam("value", value);
    }
} 