package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.BadRequestException;

public class ExcelProcessingException extends BadRequestException {
  private static final String CODE = "Lỗi khi xử lý excel";

  public ExcelProcessingException(String message) {
    if (message == null) {
      message = CODE;
    }

    setCode(message);
  }
}
