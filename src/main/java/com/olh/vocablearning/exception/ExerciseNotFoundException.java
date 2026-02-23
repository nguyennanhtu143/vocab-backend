package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.NotFoundException;

public class ExerciseNotFoundException extends NotFoundException {
  public ExerciseNotFoundException(Long id) {
    super("Exercise with id " + id + " not found");
  }
}
