package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardErrorListResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardErrorList;
import com.olh.vocablearning.exception.base.NotFoundException;
import com.olh.vocablearning.repository.FlashcardErrorListRepository;
import com.olh.vocablearning.service.FlashcardErrorListService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardErrorListServiceImpl implements FlashcardErrorListService {

  private final FlashcardErrorListRepository flashcardErrorListRepository;

  @Override
  @Transactional
  public void processSessionResults(List<CreateFlashcardSessionCardRequest> sessionCards, Integer userId, Integer deckId) {
    log.info("(processSessionResults) Processing {} session cards for user {} and deck {}", 
             sessionCards.size(), userId, deckId);

    // Extract flashcard IDs for batch query
    List<Integer> flashcardIds = sessionCards.stream()
        .map(CreateFlashcardSessionCardRequest::getFlashcardId)
        .distinct()
        .toList();

    // Batch query existing error records
    List<FlashcardErrorList> existingErrors = flashcardErrorListRepository
        .findByUserIdAndFlashcardIdsAndIsActive(userId, flashcardIds, true);
    
    // Create a map for quick lookup
    Map<Integer, FlashcardErrorList> existingErrorMap = existingErrors.stream()
        .collect(Collectors.toMap(FlashcardErrorList::getFlashcardId, error -> error));

    List<FlashcardErrorList> errorsToUpdate = new ArrayList<>();
    List<FlashcardErrorList> errorsToCreate = new ArrayList<>();

    for (CreateFlashcardSessionCardRequest card : sessionCards) {
      if (Boolean.FALSE.equals(card.getIsCorrect())) {
        // Handle incorrect answers
        FlashcardErrorList existingError = existingErrorMap.get(card.getFlashcardId());
        
        if (existingError != null) {
          // Update existing error record
          existingError.setErrorCount(existingError.getErrorCount() + 1);
          existingError.setLastErrorTime(System.currentTimeMillis());
          existingError.setAnswerTime(card.getAnswerTime());
          existingError.setSessionId(card.getSessionId());
          existingError.setIsMastered(false);
          
          // Update difficulty factor and next review time based on spaced repetition
          updateSpacedRepetitionParameters(existingError, false);
          errorsToUpdate.add(existingError);
        } else {
          // Create new error record
          FlashcardErrorList newError = FlashcardErrorList.builder()
              .userId(userId)
              .sessionId(card.getSessionId())
              .flashcardId(card.getFlashcardId())
              .deckId(deckId)
              .errorCount(1)
              .lastErrorTime(System.currentTimeMillis())
              .answerTime(card.getAnswerTime())
              .isMastered(false)
              .reviewIntervalDays(1)
              .difficultyFactor(2.5)
              .nextReviewTime(System.currentTimeMillis() + (24 * 60 * 60 * 1000)) // Next day
              .isActive(true)
              .build();
          errorsToCreate.add(newError);
        }
      } else {
        // Handle correct answers - update existing error records if they exist
        FlashcardErrorList existingError = existingErrorMap.get(card.getFlashcardId());
        if (existingError != null) {
          updateSpacedRepetitionParameters(existingError, true);
          errorsToUpdate.add(existingError);
        }
      }
    }

    // Batch save all changes
    if (!errorsToUpdate.isEmpty()) {
      flashcardErrorListRepository.saveAll(errorsToUpdate);
    }
    if (!errorsToCreate.isEmpty()) {
      flashcardErrorListRepository.saveAll(errorsToCreate);
    }
  }

  @Override
  @Transactional
  public void recordError(Integer userId, Integer sessionId, Integer flashcardId,
                          Integer deckId, Integer answerTime) {
    log.info("(recordError) Recording error for user {}, flashcard {}", userId, flashcardId);

    Optional<FlashcardErrorList> existingError = flashcardErrorListRepository
        .findByUserIdAndFlashcardIdAndIsActive(userId, flashcardId, true);

    FlashcardErrorList errorList;
    if (existingError.isPresent()) {
      // Update existing error record
      errorList = existingError.get();
      errorList.setErrorCount(errorList.getErrorCount() + 1);
      errorList.setLastErrorTime(System.currentTimeMillis());
      errorList.setAnswerTime(answerTime);
      errorList.setSessionId(sessionId);
      errorList.setIsMastered(false);
      
      // Update difficulty factor and next review time based on spaced repetition
      updateSpacedRepetitionParameters(errorList, false);
    } else {
      // Create new error record
      errorList = FlashcardErrorList.builder()
          .userId(userId)
          .sessionId(sessionId)
          .flashcardId(flashcardId)
          .deckId(deckId)
          .errorCount(1)
          .lastErrorTime(System.currentTimeMillis())
          .answerTime(answerTime)
          .isMastered(false)
          .reviewIntervalDays(1)
          .difficultyFactor(2.5)
          .nextReviewTime(System.currentTimeMillis() + (24 * 60 * 60 * 1000)) // Next day
          .isActive(true)
          .build();
    }

    errorList = flashcardErrorListRepository.save(errorList);

    convertToResponse(errorList);
  }

  @Override
  @Transactional
  public void markAsMastered(Integer userId, Integer flashcardId) {
    log.info("(markAsMastered) Marking flashcard {} as mastered for user {}", flashcardId, userId);

    Optional<FlashcardErrorList> errorList = flashcardErrorListRepository
        .findByUserIdAndFlashcardIdAndIsActive(userId, flashcardId, true);

    if (errorList.isPresent()) {
      FlashcardErrorList error = errorList.get();
      error.setIsMastered(true);
      error.setIsActive(false);
      flashcardErrorListRepository.save(error);
    }
  }

  @Override
  @Transactional
  public void markMultipleAsMastered(Integer userId, List<Integer> flashcardIds) {
    log.info("(markMultipleAsMastered) Marking {} flashcard errors as mastered for user {}", flashcardIds.size(), userId);
    
    if (!flashcardIds.isEmpty()) {
      flashcardErrorListRepository.markMultipleAsMastered(userId, flashcardIds);
    }
  }

  @Override
  public List<FlashcardErrorListResponse> getErrorsForUser(Integer userId) {
    log.info("(getErrorsForUser) Getting all errors for user {}", userId);
    
    List<FlashcardErrorList> errors = flashcardErrorListRepository
        .findByUserIdAndIsActiveOrderByLastErrorTimeDesc(userId, true);
    
    return errors.stream()
        .map(this::convertToResponse)
        .toList();
  }

  @Override
  public Page<FlashcardErrorListResponse> getErrorsForUser(Integer userId, Pageable pageable) {
    log.info("(getErrorsForUser) Getting paginated errors for user {} with pageable {}", userId, pageable);
    
    Page<FlashcardErrorList> errors = flashcardErrorListRepository
        .findByUserIdAndIsActiveOrderByLastErrorTimeDesc(userId, true, pageable);
    
    return errors.map(this::convertToResponse);
  }

  @Override
  public List<FlashcardErrorListResponse> getCardsForReview(Integer userId, int maxCards) {
    log.info("(getCardsForReview) Getting {} cards for review for user {}", maxCards, userId);
    
    Pageable pageable = PageRequest.of(0, maxCards);

    List<FlashcardErrorList> reviewCards = flashcardErrorListRepository
        .findCardsForReview(userId, System.currentTimeMillis(), pageable);
    
    return reviewCards.stream()
        .map(this::convertToResponse)
        .toList();
  }

  @Override
  public List<FlashcardErrorListResponse> getCardsForDeckReview(Integer userId, Integer deckId, int maxCards) {
    log.info("(getCardsForDeckReview) Getting {} cards for deck {} review for user {}", maxCards, deckId, userId);
    
    Pageable pageable = PageRequest.of(0, maxCards);
    
    List<FlashcardErrorList> deckErrors = flashcardErrorListRepository
        .findByUserIdAndDeckIdOrderByErrorCountWithLimit(userId, deckId, pageable);
    
    return deckErrors.stream()
        .map(this::convertToResponse)
        .toList();
  }

  @Override
  @Transactional
  public void updateReviewSchedule(Integer errorListId, boolean isCorrect) {
    log.info("(updateReviewSchedule) Updating review schedule for error {} with result {}", errorListId, isCorrect);
    
    FlashcardErrorList errorList = findById(errorListId);
    updateSpacedRepetitionParameters(errorList, isCorrect);
    flashcardErrorListRepository.save(errorList);
  }

  @Override
  @Transactional
  public void updateMultipleReviewSchedules(List<Integer> errorListIds, boolean isCorrect) {
    log.info("(updateMultipleReviewSchedules) Updating review schedules for {} errors with result {}", errorListIds.size(), isCorrect);
    
    if (!errorListIds.isEmpty()) {
      List<FlashcardErrorList> errorLists = flashcardErrorListRepository.findByIds(errorListIds);
      
      for (FlashcardErrorList errorList : errorLists) {
        updateSpacedRepetitionParameters(errorList, isCorrect);
      }
      
      flashcardErrorListRepository.saveAll(errorLists);
    }
  }

  @Override
  public Long countActiveErrors(Integer userId) {
    log.info("(countActiveErrors) Counting active errors for user {}", userId);
    return flashcardErrorListRepository.countActiveErrorsByUserId(userId);
  }

  @Override
  public FlashcardErrorList findById(Integer id) {
    return flashcardErrorListRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("FlashcardErrorList not found with id: " + id));
  }

  @Override
  public FlashcardErrorListResponse convertToResponse(FlashcardErrorList errorList) {
    return FlashcardErrorListResponse.builder()
        .id(errorList.getId())
        .userId(errorList.getUserId())
        .sessionId(errorList.getSessionId())
        .flashcardId(errorList.getFlashcardId())
        .deckId(errorList.getDeckId())
        .errorCount(errorList.getErrorCount())
        .lastErrorTime(errorList.getLastErrorTime())
        .answerTime(errorList.getAnswerTime())
        .isMastered(errorList.getIsMastered())
        .nextReviewTime(errorList.getNextReviewTime())
        .reviewIntervalDays(errorList.getReviewIntervalDays())
        .difficultyFactor(errorList.getDifficultyFactor())
        .isActive(errorList.getIsActive())
        .createdAt(errorList.getCreatedAt())
        .build();
  }

  /**
   * Update spaced repetition parameters based on SM-2 algorithm
   */
  private void updateSpacedRepetitionParameters(FlashcardErrorList errorList, boolean isCorrect) {
    if (isCorrect) {
      // Correct answer - increase interval
      if (errorList.getReviewIntervalDays() == 1) {
        errorList.setReviewIntervalDays(6);
      } else {
        int newInterval = (int) (errorList.getReviewIntervalDays() * errorList.getDifficultyFactor());
        errorList.setReviewIntervalDays(Math.min(newInterval, 365)); // Max 1 year
      }
      
      // Increase difficulty factor slightly
      double newDifficulty = errorList.getDifficultyFactor() + 0.1;
      errorList.setDifficultyFactor(Math.min(newDifficulty, 3.0));
      
      // Check if should be marked as mastered (answered correctly multiple times with long intervals)
      if (errorList.getReviewIntervalDays() >= 30 && errorList.getErrorCount() <= 2) {
        errorList.setIsMastered(true);
        errorList.setIsActive(false);
      }
    } else {
      // Incorrect answer - reset to short interval
      errorList.setReviewIntervalDays(1);
      
      // Decrease difficulty factor
      double newDifficulty = errorList.getDifficultyFactor() - 0.2;
      errorList.setDifficultyFactor(Math.max(newDifficulty, 1.3));
    }
    
    // Calculate next review time
    long nextReviewTime = System.currentTimeMillis() + 
        (errorList.getReviewIntervalDays() * 24L * 60L * 60L * 1000L);
    errorList.setNextReviewTime(nextReviewTime);
  }
}
