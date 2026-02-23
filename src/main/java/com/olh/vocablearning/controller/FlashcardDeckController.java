package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.CheckFlashcardDeckNameRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardDeckRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardDeckStatusRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import com.olh.vocablearning.facade.FlashcardDeckFacadeService;
import com.olh.vocablearning.service.FlashcardDeckService;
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
@RequestMapping("/api/v1/flashcard-decks")
@RequiredArgsConstructor
public class FlashcardDeckController {

  private final FlashcardDeckFacadeService flashcardDeckFacadeService;
  private final FlashcardDeckService flashcardDeckService;

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Page<FlashcardDeckResponse>> findAll(
        Pageable pageable
  ) {
    log.info("(findAll) pageable: {}", pageable);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardDeckFacadeService.findAll(pageable));
  }

  @GetMapping("/flash-cards")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Page<FlashcardDeckResponse>> findAllDetail(
        Pageable pageable
  ) {
    log.info("(findAllDetail) pageable: {}", pageable);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardDeckFacadeService.findAllDetail(pageable));
  }
  @GetMapping("/public")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Page<FlashcardDeckResponse>> getPublic(
        Pageable pageable
  ) {
    log.info("(getPublic) pageable: {}", pageable);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardDeckService.getAllPublic(FlashcardDeck.FlashcardDeckStatus.ACTIVE, pageable));
  }

  @GetMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardDeckResponse> findById(
        @PathVariable Integer id
  ) {
    log.info("(findById) id: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardDeckFacadeService.findById(id));
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public GeneralResponse<FlashcardDeckResponse> create(
        @Valid @RequestBody CreateFlashcardDeckRequest request
  ) {
    log.info("(create) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardDeckFacadeService.create(request));
  }

  @PutMapping("/{id}/status")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public GeneralResponse<Void> updateStatus(
        @PathVariable Integer id,
        @Valid @RequestBody UpdateFlashcardDeckStatusRequest request
  ) {
    log.info("(updateStatus) id: {}, request: {}", id, request);

    flashcardDeckFacadeService.updateStatus(id, request);

    return GeneralResponse.ofSuccess(
          SUCCESS);
  }

  @PostMapping("/check-name")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> checkName(
        @Valid @RequestBody CheckFlashcardDeckNameRequest request
  ) {
    log.info("(checkName) request: {}", request);

    flashcardDeckFacadeService.checkName(request);

    return GeneralResponse.ofSuccess(SUCCESS);
  }
}