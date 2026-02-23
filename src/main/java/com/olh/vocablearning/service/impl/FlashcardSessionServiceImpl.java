package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardSessionRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSession;
import com.olh.vocablearning.exception.flashcard.FlashcardSessionNotFoundException;
import com.olh.vocablearning.repository.FlashcardSessionRepository;
import com.olh.vocablearning.service.FlashcardSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardSessionServiceImpl implements FlashcardSessionService {

  private final FlashcardSessionRepository flashcardSessionRepository;

  @Override
  @Transactional
  public FlashcardSessionResponse createSession(Integer userId, CreateFlashcardSessionRequest request) {
    log.info("(createSession) userId: {}, request: {}", userId, request);

    FlashcardSession session = new FlashcardSession();
    session.setUserId(userId);
    session.setDeckId(request.getDeckId());
    session.setEstimatedTimeMinutes(request.getEstimatedTimeMinutes());
    session.setStartTime(System.currentTimeMillis());
    session.setStatus(FlashcardSession.SessionStatus.IN_PROGRESS);

    return mapToResponse(flashcardSessionRepository.save(session));
  }

  @Override
  @Transactional
  public FlashcardSessionResponse updateSession(Integer userId, Integer sessionId, UpdateFlashcardSessionRequest request) {
    log.info("(updateSession) userId: {}, sessionId: {}, request: {}", userId, sessionId, request);

    FlashcardSession session = flashcardSessionRepository.findByIdAndUserId(sessionId, userId)
          .orElseThrow(() -> new FlashcardSessionNotFoundException());

    if (request.getCardsStudied() != null) {
      session.setCardsStudied(request.getCardsStudied());
    }
    if (request.getCardsCorrect() != null) {
      session.setCardsCorrect(request.getCardsCorrect());
    }
    if (request.getIsPaused() != null) {
      session.setIsPaused(request.getIsPaused());
      if (request.getIsPaused()) {
        session.setPausedAt(System.currentTimeMillis());
      }
    }
    if (request.getStatus() != null) {
      session.setStatus(request.getStatus());
      if (request.getStatus() == FlashcardSession.SessionStatus.COMPLETED) {
        session.setEndTime(System.currentTimeMillis());
      }
    }

    return mapToResponse(flashcardSessionRepository.save(session));
  }

  @Override
  public FlashcardSessionResponse getSession(Integer userId, Integer sessionId) {
    log.info("(getSession) userId: {}, sessionId: {}", userId, sessionId);

    return flashcardSessionRepository.findByIdAndUserId(sessionId, userId)
          .map(this::mapToResponse)
          .orElseThrow(() -> new RuntimeException("Session not found"));
  }

  @Override
  public FlashcardSession getSessionEntity(Integer sessionId) {
    log.info("(getSessionEntity) sessionId: {}", sessionId);
    
    return flashcardSessionRepository.findById(sessionId)
          .orElseThrow(() -> new FlashcardSessionNotFoundException());
  }

  @Override
  public List<FlashcardSessionResponse> getUserSessions(Integer userId) {
    log.info("(getUserSessions) userId: {}", userId);

    return flashcardSessionRepository.findByUserId(userId)
          .stream()
          .map(this::mapToResponse)
          .collect(Collectors.toList());
  }

  @Override
  public List<FlashcardSessionResponse> getUserSessionsByStatus(Integer userId, FlashcardSession.SessionStatus status) {
    log.info("(getUserSessionsByStatus) userId: {}, status: {}", userId, status);

    return flashcardSessionRepository.findByUserIdAndStatus(userId, status)
          .stream()
          .map(this::mapToResponse)
          .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public void deleteSession(Integer userId, Integer sessionId) {
    log.info("(deleteSession) userId: {}, sessionId: {}", userId, sessionId);

    FlashcardSession session = flashcardSessionRepository.findByIdAndUserId(sessionId, userId)
          .orElseThrow(() -> new RuntimeException("Session not found"));

    flashcardSessionRepository.delete(session);
  }

  @Override
  @Transactional
  public void incrementCardsStudied(Integer sessionId) {
    log.info("(incrementCardsStudied) sessionId: {}", sessionId);

    FlashcardSession session = flashcardSessionRepository.findById(sessionId)
          .orElseThrow(() -> new FlashcardSessionNotFoundException());

    session.setCardsStudied(session.getCardsStudied() + 1);

    flashcardSessionRepository.save(session);
  }

  @Override
  @Transactional
  public void incrementCardsCorrect(Integer sessionId) {
    log.info("(incrementCardsCorrect) sessionId: {}", sessionId);

    FlashcardSession session = flashcardSessionRepository.findById(sessionId)
          .orElseThrow(() -> new FlashcardSessionNotFoundException());

    session.setCardsCorrect(session.getCardsCorrect() + 1);

    flashcardSessionRepository.save(session);
  }

  private FlashcardSessionResponse mapToResponse(FlashcardSession session) {
    return FlashcardSessionResponse.builder()
          .id(session.getId())
          .userId(session.getUserId())
          .deckId(session.getDeckId())
          .cardsStudied(session.getCardsStudied())
          .cardsCorrect(session.getCardsCorrect())
          .estimatedTimeMinutes(session.getEstimatedTimeMinutes())
          .isPaused(session.getIsPaused())
          .pausedAt(session.getPausedAt())
          .startTime(session.getStartTime())
          .endTime(session.getEndTime())
          .status(session.getStatus())
          .build();
  }
} 