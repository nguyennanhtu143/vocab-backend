package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSettingsResponse;

public interface FlashcardSettingsFacadeService {
  FlashcardSettingsResponse create(CreateFlashcardSettingsRequest request);

  FlashcardSettingsResponse update(Integer id, CreateFlashcardSettingsRequest request);

  FlashcardSettingsResponse findById(Integer id);

  FlashcardSettingsResponse findByUserId(Integer userId);

  void delete(Integer id);
} 