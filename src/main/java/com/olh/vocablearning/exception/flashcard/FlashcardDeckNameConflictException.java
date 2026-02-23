package com.olh.vocablearning.exception.flashcard;

import com.olh.vocablearning.exception.base.ConflictException;

public class FlashcardDeckNameConflictException extends ConflictException {
  public FlashcardDeckNameConflictException() {
    super("com.olh.vocablearning.exception.flashcard.FlashcardDeckNameConflictException");
  }
} 