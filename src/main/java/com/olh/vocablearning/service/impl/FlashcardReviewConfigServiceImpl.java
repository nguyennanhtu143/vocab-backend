package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardReviewConfigResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;
import com.olh.vocablearning.exception.ResourceNotFoundException;
import com.olh.vocablearning.repository.FlashcardReviewConfigRepository;
import com.olh.vocablearning.service.FlashcardReviewConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardReviewConfigServiceImpl implements FlashcardReviewConfigService {

  private final FlashcardReviewConfigRepository flashcardReviewConfigRepository;

  @Override
  @Transactional
  public FlashcardReviewConfig create(CreateFlashcardReviewConfigRequest request) {
    log.info("(create) Creating review config for user: {}", request.getUserId());
    
    // Check if config already exists for this user
    if (flashcardReviewConfigRepository.existsByUserId(request.getUserId())) {
      throw new IllegalArgumentException("Review config already exists for user: " + request.getUserId());
    }

    FlashcardReviewConfig config = FlashcardReviewConfig.builder()
        .userId(request.getUserId())
        .maxCardsPerDay(request.getMaxCardsPerDay())
        .minCardsPerDay(request.getMinCardsPerDay())
        .enableDailyReview(request.getEnableDailyReview())
        .enableWeeklyReview(request.getEnableWeeklyReview())
        .reviewTime(request.getReviewTime())
        .dailyReviewCron(request.getDailyReviewCron())
        .weeklyReviewCron(request.getWeeklyReviewCron())
        .isActive(request.getIsActive())
        .build();

    config.setCreatedBy(request.getUserId().longValue());
    return flashcardReviewConfigRepository.save(config);
  }

  @Override
  @Transactional
  public FlashcardReviewConfig update(Integer id, CreateFlashcardReviewConfigRequest request) {
    log.info("(update) Updating review config id: {}", id);
    
    FlashcardReviewConfig existing = findById(id);
    setProperties(existing, request);
    
    return flashcardReviewConfigRepository.save(existing);
  }

  @Override
  public FlashcardReviewConfig findById(Integer id) {
    return flashcardReviewConfigRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("FlashcardReviewConfig not found with id: " + id));
  }

  @Override
  public FlashcardReviewConfig findByUserId(Integer userId) {
    return flashcardReviewConfigRepository.findByUserId(userId)
        .orElseThrow(() -> new ResourceNotFoundException("FlashcardReviewConfig not found for user: " + userId));
  }

  @Override
  @Transactional
  public void delete(Integer id) {
    if (!flashcardReviewConfigRepository.existsById(id)) {
      throw new ResourceNotFoundException("FlashcardReviewConfig not found with id: " + id);
    }
    flashcardReviewConfigRepository.deleteById(id);
  }

  private void setProperties(FlashcardReviewConfig existing, CreateFlashcardReviewConfigRequest request) {
    if (request.getMaxCardsPerDay() != null) {
      existing.setMaxCardsPerDay(request.getMaxCardsPerDay());
    }
    if (request.getMinCardsPerDay() != null) {
      existing.setMinCardsPerDay(request.getMinCardsPerDay());
    }
    if (request.getEnableDailyReview() != null) {
      existing.setEnableDailyReview(request.getEnableDailyReview());
    }
    if (request.getEnableWeeklyReview() != null) {
      existing.setEnableWeeklyReview(request.getEnableWeeklyReview());
    }
    if (request.getReviewTime() != null) {
      existing.setReviewTime(request.getReviewTime());
    }
    if (request.getDailyReviewCron() != null) {
      existing.setDailyReviewCron(request.getDailyReviewCron());
    }
    if (request.getWeeklyReviewCron() != null) {
      existing.setWeeklyReviewCron(request.getWeeklyReviewCron());
    }
    if (request.getIsActive() != null) {
      existing.setIsActive(request.getIsActive());
    }
  }

  @Override
  public FlashcardReviewConfigResponse mapToResponse(FlashcardReviewConfig config) {
    return FlashcardReviewConfigResponse.builder()
        .id(config.getId())
        .userId(config.getUserId())
        .maxCardsPerDay(config.getMaxCardsPerDay())
        .minCardsPerDay(config.getMinCardsPerDay())
        .enableDailyReview(config.getEnableDailyReview())
        .enableWeeklyReview(config.getEnableWeeklyReview())
        .reviewTime(config.getReviewTime())
        .dailyReviewCron(config.getDailyReviewCron())
        .weeklyReviewCron(config.getWeeklyReviewCron())
        .isActive(config.getIsActive())
        .createdAt(config.getCreatedAt())
        .lastUpdatedAt(config.getLastUpdatedAt())
        .build();
  }
}
