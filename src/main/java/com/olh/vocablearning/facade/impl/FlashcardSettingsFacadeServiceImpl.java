package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSettingsResponse;
import com.olh.vocablearning.facade.FlashcardSettingsFacadeService;
import com.olh.vocablearning.service.FlashcardSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardSettingsFacadeServiceImpl implements FlashcardSettingsFacadeService {

  private final FlashcardSettingsService flashcardSettingsService;

  @Override
  public FlashcardSettingsResponse create(CreateFlashcardSettingsRequest request) {
    return flashcardSettingsService.mapToResponse(
          flashcardSettingsService.create(request)
    );
  }

  @Override
  public FlashcardSettingsResponse update(Integer id, CreateFlashcardSettingsRequest request) {
    return flashcardSettingsService.mapToResponse(
          flashcardSettingsService.update(id, request)
    );
  }

  @Override
  public FlashcardSettingsResponse findById(Integer id) {
    return flashcardSettingsService.mapToResponse(
          flashcardSettingsService.findById(id)
    );
  }

  @Override
  public FlashcardSettingsResponse findByUserId(Integer userId) {
    return flashcardSettingsService.mapToResponse(
          flashcardSettingsService.findByUserId(userId)
    );
  }

  @Override
  public void delete(Integer id) {
    flashcardSettingsService.delete(id);
  }
} 