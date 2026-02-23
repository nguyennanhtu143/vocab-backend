package com.olh.vocablearning.exception.auth;

import com.olh.vocablearning.exception.base.BadRequestException;

public class PasswordIncorrectException extends BadRequestException {
  public PasswordIncorrectException(){
    super("com.olh.vocablearning.exception.auth.PasswordIncorrectException");
  }
}
