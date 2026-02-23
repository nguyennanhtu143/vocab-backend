package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardResponse;
import com.olh.vocablearning.facade.FlashcardFacadeService;
import com.olh.vocablearning.service.FlashcardDeckService;
import com.olh.vocablearning.service.FlashcardService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardFacadeServiceImpl implements FlashcardFacadeService {
  private final FlashcardService flashcardService;
  private final FlashcardDeckService flashcardDeckService;

  @Override
  @Transactional
  public FlashcardResponse create(CreateFlashcardRequest request) {
    log.info("(create) request: {}", request);

    // Get the current max order index for the deck
    Integer maxOrderIndex = flashcardService.findMaxOrderIndexByDeckId(request.getDeckId());
    int newOrderIndex = (maxOrderIndex != null) ? maxOrderIndex + 1 : 0;

    // Create the flashcard with the new order index
    FlashcardResponse flashcard = flashcardService.create(request, newOrderIndex);

    // Increment the card count in the deck
    flashcardDeckService.incrementCardCount(request.getDeckId());

    return flashcard;
  }

  @Override
  public Page<FlashcardResponse> findByDeckId(Integer deckId, Pageable pageable) {
    log.info("(findByDeckId) deckId: {}, pageable: {}", deckId, pageable);
    return flashcardService.findByDeckId(deckId, pageable);
  }
}
