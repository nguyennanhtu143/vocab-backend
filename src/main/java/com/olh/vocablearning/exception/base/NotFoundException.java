package com.olh.vocablearning.exception.base;

import static com.olh.vocablearning.exception.base.StatusConstants.NOT_FOUND;

public class NotFoundException extends BaseException {
  private static final String DEFAULT_CODE = "com.example.core.exception.base.NotFoundException";

  public NotFoundException() {
    super(DEFAULT_CODE, "Not found", NOT_FOUND, null);
  }

  public NotFoundException(String code) {
    super(code, "", NOT_FOUND, null);
  }
}
