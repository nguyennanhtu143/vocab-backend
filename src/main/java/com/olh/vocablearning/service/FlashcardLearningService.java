package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardLearningStatusRequest;
import com.olh.vocablearning.entity.flashcard.FlashcardLearningHistory;

public interface FlashcardLearningService {
  FlashcardLearningHistory updateLearningStatus(UpdateFlashcardLearningStatusRequest request);
} 