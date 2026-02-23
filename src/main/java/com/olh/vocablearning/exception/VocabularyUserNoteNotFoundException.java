package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.BadRequestException;

public class VocabularyUserNoteNotFoundException extends BadRequestException {
  private static final String ERROR_CODE = "Không tìm thấy ghi chú từ vựng";

  public VocabularyUserNoteNotFoundException() {
    super(ERROR_CODE);
  }
}