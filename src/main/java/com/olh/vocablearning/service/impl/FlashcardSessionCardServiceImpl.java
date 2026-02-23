package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionCardResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSessionCard;
import com.olh.vocablearning.exception.flashcard.FlashcardSessionCardNotFoundException;
import com.olh.vocablearning.repository.FlashcardSessionCardRepository;
import com.olh.vocablearning.service.FlashcardSessionCardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardSessionCardServiceImpl implements FlashcardSessionCardService {
  private final FlashcardSessionCardRepository flashcardSessionCardRepository;

  @Override
  @Transactional
  public FlashcardSessionCardResponse create(CreateFlashcardSessionCardRequest request) {
    log.info("(create) request: {}", request);

    FlashcardSessionCard sessionCard = FlashcardSessionCard.builder()
          .sessionId(request.getSessionId())
          .flashcardId(request.getFlashcardId())
          .isCorrect(request.getIsCorrect())
          .answerTime(request.getAnswerTime())
          .build();

    sessionCard = flashcardSessionCardRepository.save(sessionCard);

    return convertToResponse(sessionCard);
  }

  @Override
  @Transactional
  public List<FlashcardSessionCardResponse> createBatch(List<CreateFlashcardSessionCardRequest> requests) {
    log.info("(createBatch) Processing {} requests", requests.size());

    List<FlashcardSessionCard> sessionCards = new ArrayList<>();
    for (CreateFlashcardSessionCardRequest request : requests) {
      FlashcardSessionCard sessionCard = FlashcardSessionCard.builder()
            .sessionId(request.getSessionId())
            .flashcardId(request.getFlashcardId())
            .isCorrect(request.getIsCorrect())
            .answerTime(request.getAnswerTime())
            .build();
      sessionCards.add(sessionCard);
    }

    List<FlashcardSessionCard> savedCards = flashcardSessionCardRepository.saveAll(sessionCards);
    return savedCards.stream()
          .map(this::convertToResponse)
          .toList();
  }

  @Override
  public Page<FlashcardSessionCardResponse> findBySessionId(Integer sessionId, Pageable pageable) {
    log.info("(findBySessionId) sessionId: {}, pageable: {}", sessionId, pageable);
    return flashcardSessionCardRepository.findBySessionId(sessionId, pageable)
          .map(this::convertToResponse);
  }

  @Override
  public FlashcardSessionCardResponse findById(Integer id) {
    log.info("(findById) id: {}", id);
    return flashcardSessionCardRepository.findById(id)
          .map(this::convertToResponse)
          .orElseThrow(() -> new FlashcardSessionCardNotFoundException());
  }

  @Override
  @Transactional
  public void delete(Integer id) {
    log.info("(delete) id: {}", id);
    if (!flashcardSessionCardRepository.existsById(id)) {
      throw new FlashcardSessionCardNotFoundException();
    }
    flashcardSessionCardRepository.deleteById(id);
  }

  @Override
  public FlashcardSessionCardResponse findBySessionIdAndFlashcardId(Integer sessionId, Integer flashcardId) {
    log.info("(findBySessionIdAndFlashcardId) sessionId: {}, flashcardId: {}", sessionId, flashcardId);

    return flashcardSessionCardRepository.findBySessionIdAndFlashcardId(sessionId, flashcardId)
          .map(this::convertToResponse)
          .orElse(null);
  }

  private FlashcardSessionCardResponse convertToResponse(FlashcardSessionCard sessionCard) {
    return FlashcardSessionCardResponse.builder()
          .id(sessionCard.getId())
          .sessionId(sessionCard.getSessionId())
          .flashcardId(sessionCard.getFlashcardId())
          .isCorrect(sessionCard.getIsCorrect())
          .answerTime(sessionCard.getAnswerTime())
          .build();
  }
} 