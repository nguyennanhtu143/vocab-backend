package com.olh.vocablearning.exception.user;

import com.olh.vocablearning.exception.base.ConflictException;

public class UserConflictException extends ConflictException {
    public UserConflictException() {
        super("com.olh.vocablearning.exception.user.UserConflictException");
    }

    public UserConflictException(String field, String value) {
        super("com.olh.vocablearning.exception.user.UserConflictException");
        this.addParam("field", field);
        this.addParam("value", value);
    }
} 