package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.BadRequestException;

public class InvalidExcelFormatException extends BadRequestException {
  private static final String CODE = "Lỗi định dạng";

  public InvalidExcelFormatException(String message) {
    if (message == null) {
      message = CODE;
    }

    setCode(message);
  }
}
