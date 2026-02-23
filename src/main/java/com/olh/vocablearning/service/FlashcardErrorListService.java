package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardErrorListResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardErrorList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FlashcardErrorListService {

  void processSessionResults(List<CreateFlashcardSessionCardRequest> sessionCards, Integer userId, Integer deckId);

  void recordError(Integer userId, Integer sessionId, Integer flashcardId,
                   Integer deckId, Integer answerTime);

  void markAsMastered(Integer userId, Integer flashcardId);

  void markMultipleAsMastered(Integer userId, List<Integer> flashcardIds);

  List<FlashcardErrorListResponse> getErrorsForUser(Integer userId);

  Page<FlashcardErrorListResponse> getErrorsForUser(Integer userId, Pageable pageable);

  List<FlashcardErrorListResponse> getCardsForReview(Integer userId, int maxCards);

  List<FlashcardErrorListResponse> getCardsForDeckReview(Integer userId, Integer deckId, int maxCards);

  void updateReviewSchedule(Integer errorListId, boolean isCorrect);

  void updateMultipleReviewSchedules(List<Integer> errorListIds, boolean isCorrect);

  Long countActiveErrors(Integer userId);

  FlashcardErrorList findById(Integer id);

  FlashcardErrorListResponse convertToResponse(FlashcardErrorList errorList);
}

