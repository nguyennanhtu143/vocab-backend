package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.BadRequestException;

public class VocabularyNotFoundException extends BadRequestException {

  private static final String ERROR_CODE = "Không tìm thấy từ vựng";

  public VocabularyNotFoundException() {
    super(ERROR_CODE);
  }
}
