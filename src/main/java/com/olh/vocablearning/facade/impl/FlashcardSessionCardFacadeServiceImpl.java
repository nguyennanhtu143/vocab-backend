package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionCardResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSession;
import com.olh.vocablearning.facade.FlashcardSessionCardFacadeService;
import com.olh.vocablearning.service.FlashcardErrorListService;
import com.olh.vocablearning.service.FlashcardSessionCardService;
import com.olh.vocablearning.service.FlashcardSessionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardSessionCardFacadeServiceImpl implements FlashcardSessionCardFacadeService {
  private final FlashcardSessionCardService flashcardSessionCardService;
  private final FlashcardSessionService flashcardSessionService;
  private final FlashcardErrorListService flashcardErrorListService;

  @Override
  @Transactional
  public FlashcardSessionCardResponse create(CreateFlashcardSessionCardRequest request) {
    log.info("(create) request: {}", request);

    // Check if the card already exists in the session
    FlashcardSessionCardResponse existingCard = flashcardSessionCardService.findBySessionIdAndFlashcardId(
          request.getSessionId(), request.getFlashcardId());

    if (existingCard != null) {
      log.info("(create) Card already exists in session, returning existing card");
      return existingCard;
    }

    // Create the session card
    FlashcardSessionCardResponse response = flashcardSessionCardService.create(request);

    // Update session statistics
    flashcardSessionService.incrementCardsStudied(request.getSessionId());
    if (Boolean.TRUE.equals(request.getIsCorrect())) {
      flashcardSessionService.incrementCardsCorrect(request.getSessionId());
    }

    return response;
  }

  @Override
  public Page<FlashcardSessionCardResponse> findBySessionId(Integer sessionId, Pageable pageable) {
    log.info("(findBySessionId) sessionId: {}, pageable: {}", sessionId, pageable);
    return flashcardSessionCardService.findBySessionId(sessionId, pageable);
  }

  @Override
  public FlashcardSessionCardResponse findById(Integer id) {
    log.info("(findById) id: {}", id);
    return flashcardSessionCardService.findById(id);
  }

  @Override
  public void delete(Integer id) {
    log.info("(delete) id: {}", id);
    flashcardSessionCardService.delete(id);
  }

  @Override
  @Transactional
  public List<FlashcardSessionCardResponse> createBatch(List<CreateFlashcardSessionCardRequest> requests) {
    log.info("(createBatch) Processing {} requests", requests.size());

    List<FlashcardSessionCardResponse> responses = new ArrayList<>();
    Integer userId = getCurrentUserId();

    // Get deck ID from the first session card (assuming all cards belong to same session/deck)
    Integer deckId = null;
    if (!requests.isEmpty()) {
      FlashcardSession session = flashcardSessionService.getSessionEntity(requests.getFirst().getSessionId());
      deckId = session.getDeckId();
    }

    for (CreateFlashcardSessionCardRequest request : requests) {
      // Check if the card already exists in the session
      FlashcardSessionCardResponse existingCard = flashcardSessionCardService.findBySessionIdAndFlashcardId(
            request.getSessionId(), request.getFlashcardId());

      if (existingCard != null) {
        log.info("(createBatch) Card already exists in session, adding existing card");
        responses.add(existingCard);
        continue;
      }

      // Create the session card
      FlashcardSessionCardResponse response = flashcardSessionCardService.create(request);
      responses.add(response);

      // Update session statistics
      flashcardSessionService.incrementCardsStudied(request.getSessionId());
      if (Boolean.TRUE.equals(request.getIsCorrect())) {
        flashcardSessionService.incrementCardsCorrect(request.getSessionId());
      }
    }

    // Process session results for error tracking
    if (deckId != null) {
      flashcardErrorListService.processSessionResults(requests, userId, deckId);
    }

    return responses;
  }
} 