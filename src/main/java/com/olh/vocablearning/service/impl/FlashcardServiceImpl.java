package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardResponse;
import com.olh.vocablearning.entity.flashcard.Flashcard;
import com.olh.vocablearning.repository.FlashcardRepository;
import com.olh.vocablearning.service.FlashcardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardServiceImpl implements FlashcardService {

  private final FlashcardRepository flashcardRepository;

  @Override
  @Transactional
  public FlashcardResponse create(CreateFlashcardRequest request, int orderIndex) {
    log.info("(create) request: {}, orderIndex: {}", request, orderIndex);

    // Create new flashcard
    Flashcard flashcard = Flashcard.builder()
          .deckId(request.getDeckId())
          .customFront(request.getFrontContent())
          .customBack(request.getBackContent())
          .customAudioUrl(request.getAudioUrl())
          .customExample(request.getExample())
          .note(request.getNote())
          .orderIndex(orderIndex)
          .isActive(true)
          .build();

    flashcard = flashcardRepository.save(flashcard);

    return convertToResponse(flashcard);
  }

  @Override
  public Page<FlashcardResponse> findByDeckId(Integer deckId, Pageable pageable) {
    log.info("(findByDeckId) deckId: {}, pageable: {}", deckId, pageable);

    Page<Flashcard> flashcards = flashcardRepository.findByDeckIdAndIsActiveTrue(deckId, pageable);

    return flashcards.map(this::convertToResponse);
  }

  @Override
  public Integer findMaxOrderIndexByDeckId(Integer deckId) {
    log.info("(findMaxOrderIndexByDeckId) deckId: {}", deckId);
    return flashcardRepository.findMaxOrderIndexByDeckId(deckId);
  }

  private FlashcardResponse convertToResponse(Flashcard flashcard) {
    return FlashcardResponse.builder()
          .id(flashcard.getId())
          .deckId(flashcard.getDeckId())
          .frontContent(flashcard.getCustomFront())
          .backContent(flashcard.getCustomBack())
          .audioUrl(flashcard.getCustomAudioUrl())
          .example(flashcard.getCustomExample())
          .note(flashcard.getNote())
          .orderIndex(flashcard.getOrderIndex())
          .isActive(flashcard.getIsActive())
          .build();
  }
} 