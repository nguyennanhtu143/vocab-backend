package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardReviewConfigResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;

public interface FlashcardReviewConfigService {
  FlashcardReviewConfig create(CreateFlashcardReviewConfigRequest request);

  FlashcardReviewConfig update(Integer id, CreateFlashcardReviewConfigRequest request);

  FlashcardReviewConfig findById(Integer id);

  FlashcardReviewConfig findByUserId(Integer userId);

  void delete(Integer id);

  FlashcardReviewConfigResponse mapToResponse(FlashcardReviewConfig config);
}
