package com.olh.vocablearning.exception.user;

import com.olh.vocablearning.exception.base.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException() {
        super("com.olh.vocablearning.exception.user.UserNotFoundException");
    }

    public UserNotFoundException(Long userId) {
        super("com.olh.vocablearning.exception.user.UserNotFoundException");
        this.addParam("userId", String.valueOf(userId));
    }
} 