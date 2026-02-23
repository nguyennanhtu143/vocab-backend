package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSettingsResponse;
import com.olh.vocablearning.facade.FlashcardSettingsFacadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-settings")
@RequiredArgsConstructor
public class FlashcardSettingsController {

  private final FlashcardSettingsFacadeService flashcardSettingsFacadeService;

  @PostMapping
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSettingsResponse> create(
        @Valid @RequestBody CreateFlashcardSettingsRequest request) {
    log.info("(create) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSettingsFacadeService.create(request)
    );
  }

  @PutMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSettingsResponse> update(
        @PathVariable Integer id,
        @Valid @RequestBody CreateFlashcardSettingsRequest request) {
    log.info("(update) id: {}, request: {}", id, request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSettingsFacadeService.update(id, request)
    );
  }

  @GetMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSettingsResponse> findById(@PathVariable Integer id) {
    log.info("(findById) id: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSettingsFacadeService.findById(id)
    );
  }

  @GetMapping("/user/{userId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSettingsResponse> findByUserId(@PathVariable Integer userId) {
    log.info("(findByUserId) userId: {}", userId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSettingsFacadeService.findByUserId(userId)
    );
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> delete(@PathVariable Integer id) {
    log.info("(delete) id: {}", id);

    flashcardSettingsFacadeService.delete(id);

    return GeneralResponse.ofSuccess(
          SUCCESS
    );
  }
} 