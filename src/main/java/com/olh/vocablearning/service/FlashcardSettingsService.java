package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSettingsResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSettings;

public interface FlashcardSettingsService {
  FlashcardSettings create(CreateFlashcardSettingsRequest request);

  FlashcardSettings update(Integer id, CreateFlashcardSettingsRequest request);

  FlashcardSettings findById(Integer id);

  FlashcardSettings findByUserId(Integer userId);

  void delete(Integer id);

  FlashcardSettingsResponse mapToResponse(FlashcardSettings settings);
} 