package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardReviewConfigResponse;

public interface FlashcardReviewConfigFacadeService {
  FlashcardReviewConfigResponse create(CreateFlashcardReviewConfigRequest request);

  FlashcardReviewConfigResponse update(Integer id, CreateFlashcardReviewConfigRequest request);

  FlashcardReviewConfigResponse findById(Integer id);

  FlashcardReviewConfigResponse findByUserId(Integer userId);

  void delete(Integer id);
}
