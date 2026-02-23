package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardResponse;
import com.olh.vocablearning.facade.FlashcardFacadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcards")
@RequiredArgsConstructor
public class FlashcardController {

  private final FlashcardFacadeService flashcardFacadeService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public GeneralResponse<FlashcardResponse> create(
        @Valid @RequestBody CreateFlashcardRequest request
  ) {
    log.info("(create) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardFacadeService.create(request));
  }

  @GetMapping("/decks/{deckId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Page<FlashcardResponse>> findByDeckId(
        @PathVariable Integer deckId,
        Pageable pageable
  ) {
    log.info("(findByDeckId) deckId: {}, pageable: {}", deckId, pageable);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardFacadeService.findByDeckId(deckId, pageable));
  }
} 