package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSettingsResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSettings;
import com.olh.vocablearning.exception.ResourceNotFoundException;
import com.olh.vocablearning.repository.FlashcardSettingsRepository;
import com.olh.vocablearning.service.FlashcardSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardSettingsServiceImpl implements FlashcardSettingsService {

  private final FlashcardSettingsRepository flashcardSettingsRepository;

  @Override
  @Transactional
  public FlashcardSettings create(CreateFlashcardSettingsRequest request) {
    FlashcardSettings settings = FlashcardSettings.builder()
          .userId(request.getUserId())
          .cardsPerSession(request.getCardsPerSession())
          .cardFaceOrder(request.getCardFaceOrder())
          .autoAudio(request.getAutoAudio())
          .showExamples(request.getShowExamples())
          .build();

    return flashcardSettingsRepository.save(settings);
  }

  @Override
  @Transactional
  public FlashcardSettings update(Integer id, CreateFlashcardSettingsRequest request) {
    FlashcardSettings existing = findById(id);

    this.setProperties(existing, request);

    return flashcardSettingsRepository.save(existing);
  }

  @Override
  public FlashcardSettings findById(Integer id) {
    return flashcardSettingsRepository.findById(id)
          .orElseThrow(() -> new ResourceNotFoundException("FlashcardSettings not found with id: " + id));
  }

  @Override
  public FlashcardSettings findByUserId(Integer userId) {
    return flashcardSettingsRepository.findByUserId(userId)
          .orElseThrow(() -> new ResourceNotFoundException("FlashcardSettings not found for user: " + userId));
  }

  @Override
  @Transactional
  public void delete(Integer id) {
    if (!flashcardSettingsRepository.existsById(id)) {
      throw new ResourceNotFoundException("FlashcardSettings not found with id: " + id);
    }
    flashcardSettingsRepository.deleteById(id);
  }

  private void setProperties(FlashcardSettings existing , CreateFlashcardSettingsRequest request){
    if (request.getCardsPerSession() != null) {
      existing.setCardsPerSession(request.getCardsPerSession());
    }
    if (request.getCardFaceOrder() != null) {
      existing.setCardFaceOrder(request.getCardFaceOrder());
    }
    if (request.getAutoAudio() != null) {
      existing.setAutoAudio(request.getAutoAudio());
    }
    if (request.getShowExamples() != null) {
      existing.setShowExamples(request.getShowExamples());
    }
  }

  public FlashcardSettingsResponse mapToResponse(FlashcardSettings settings) {
    return FlashcardSettingsResponse.builder()
          .id(settings.getId())
          .userId(settings.getUserId())
          .cardsPerSession(settings.getCardsPerSession())
          .cardFaceOrder(settings.getCardFaceOrder())
          .autoAudio(settings.getAutoAudio())
          .showExamples(settings.getShowExamples())
          .build();
  }
} 