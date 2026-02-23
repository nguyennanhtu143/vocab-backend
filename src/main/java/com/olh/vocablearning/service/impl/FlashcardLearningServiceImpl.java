package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardLearningStatusRequest;
import com.olh.vocablearning.entity.flashcard.FlashcardLearningHistory;
import com.olh.vocablearning.repository.FlashcardLearningHistoryRepository;
import com.olh.vocablearning.service.FlashcardLearningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardLearningServiceImpl implements FlashcardLearningService {

  private final FlashcardLearningHistoryRepository flashcardLearningHistoryRepository;

  @Override
  @Transactional
  public FlashcardLearningHistory updateLearningStatus(UpdateFlashcardLearningStatusRequest request) {
    log.info("(updateLearningStatus) request: {}", request);

    // Calculate learning parameters based on status
    LearningParameters parameters = calculateLearningParameters(request.getStatus());

    // Perform upsert
    flashcardLearningHistoryRepository.upsert(
          request.getUserId(),
          request.getFlashcardId(),
          request.getStatus().name(),
          parameters.nextReviewDate,
          parameters.easeFactor,
          parameters.interval,
          parameters.repetitions
    );

    // Return the updated record
    return flashcardLearningHistoryRepository
          .findByUserIdAndFlashcardId(request.getUserId(), request.getFlashcardId())
          .orElseThrow(() -> new RuntimeException("Failed to retrieve updated record"));
  }

  private LearningParameters calculateLearningParameters(FlashcardLearningHistory.LearningStatus status) {
    LearningParameters parameters = new LearningParameters();

    switch (status) {
      case KNOWN:
        // Get current parameters or use defaults
        parameters.repetitions = 1; // Will be incremented in the next review
        parameters.easeFactor = 2.5f;
        parameters.interval = 1;
        parameters.nextReviewDate = System.currentTimeMillis() + (parameters.interval * 24 * 60 * 60 * 1000L);
        break;
      case UNKNOWN:
        parameters.repetitions = 0;
        parameters.easeFactor = 2.5f;
        parameters.interval = 1;
        parameters.nextReviewDate = System.currentTimeMillis() + (24 * 60 * 60 * 1000L);
        break;
      case REVIEWING:
        parameters.repetitions = 0;
        parameters.easeFactor = 2.5f;
        parameters.interval = 1;
        parameters.nextReviewDate = System.currentTimeMillis();
        break;
    }

    return parameters;
  }

  private static class LearningParameters {
    int repetitions;
    float easeFactor;
    int interval;
    long nextReviewDate;
  }
} 