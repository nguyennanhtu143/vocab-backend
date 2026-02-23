package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardSessionRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSession;

import java.util.List;

public interface FlashcardSessionService {
  FlashcardSessionResponse createSession(Integer userId, CreateFlashcardSessionRequest request);

  FlashcardSessionResponse updateSession(Integer userId, Integer sessionId, UpdateFlashcardSessionRequest request);

  FlashcardSessionResponse getSession(Integer userId, Integer sessionId);

  FlashcardSession getSessionEntity(Integer sessionId);

  List<FlashcardSessionResponse> getUserSessions(Integer userId);

  List<FlashcardSessionResponse> getUserSessionsByStatus(Integer userId, FlashcardSession.SessionStatus status);

  void deleteSession(Integer userId, Integer sessionId);

  void incrementCardsStudied(Integer sessionId);

  void incrementCardsCorrect(Integer sessionId);
} 