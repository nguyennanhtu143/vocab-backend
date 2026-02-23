package com.olh.vocablearning.exception.base;


import static com.olh.vocablearning.exception.base.StatusConstants.UNAUTHORIZED;

public class UnauthorizedException extends BaseException {

  private static final String DEFAULT_CODE = "com.example.core.exception.base.UnauthorizedException";

  public UnauthorizedException() {
    super(DEFAULT_CODE, "Unauthorized", UNAUTHORIZED, null);
  }

  public UnauthorizedException(String code) {
    super(code, "", UNAUTHORIZED, null);
  }
}
