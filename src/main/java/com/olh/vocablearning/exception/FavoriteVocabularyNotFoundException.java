package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.BadRequestException;

public class FavoriteVocabularyNotFoundException extends BadRequestException {

  private static final String ERROR_CODE = "Không tìm thấy từ vựng yêu thích";

  public FavoriteVocabularyNotFoundException() {
    setCode(ERROR_CODE);
  }

}
