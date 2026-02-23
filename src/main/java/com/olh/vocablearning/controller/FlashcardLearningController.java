package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardLearningStatusRequest;
import com.olh.vocablearning.entity.flashcard.FlashcardLearningHistory;
import com.olh.vocablearning.service.FlashcardLearningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-learning")
@RequiredArgsConstructor
public class FlashcardLearningController {

  private final FlashcardLearningService flashcardLearningService;

  @PostMapping("/status")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardLearningHistory> updateLearningStatus(
        @Valid @RequestBody UpdateFlashcardLearningStatusRequest request
  ) {
    log.info("(updateLearningStatus) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardLearningService.updateLearningStatus(request));
  }
} 