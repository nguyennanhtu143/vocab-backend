package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardReviewConfigResponse;
import com.olh.vocablearning.facade.FlashcardReviewConfigFacadeService;
import com.olh.vocablearning.service.FlashcardReviewConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardReviewConfigFacadeServiceImpl implements FlashcardReviewConfigFacadeService {

  private final FlashcardReviewConfigService flashcardReviewConfigService;

  @Override
  public FlashcardReviewConfigResponse create(CreateFlashcardReviewConfigRequest request) {
    return flashcardReviewConfigService.mapToResponse(
        flashcardReviewConfigService.create(request)
    );
  }

  @Override
  public FlashcardReviewConfigResponse update(Integer id, CreateFlashcardReviewConfigRequest request) {
    return flashcardReviewConfigService.mapToResponse(
        flashcardReviewConfigService.update(id, request)
    );
  }

  @Override
  public FlashcardReviewConfigResponse findById(Integer id) {
    return flashcardReviewConfigService.mapToResponse(
        flashcardReviewConfigService.findById(id)
    );
  }

  @Override
  public FlashcardReviewConfigResponse findByUserId(Integer userId) {
    return flashcardReviewConfigService.mapToResponse(
        flashcardReviewConfigService.findByUserId(userId)
    );
  }

  @Override
  public void delete(Integer id) {
    flashcardReviewConfigService.delete(id);
  }
}
