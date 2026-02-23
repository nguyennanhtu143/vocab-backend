package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.CheckFlashcardDeckNameRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardDeckRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardDeckStatusRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FlashcardDeckService {
  Page<FlashcardDeckResponse> findAll(Integer userId, FlashcardDeck.FlashcardDeckStatus status, Pageable pageable);

  Page<FlashcardDeckResponse> getAllPublic(FlashcardDeck.FlashcardDeckStatus status, Pageable pageable);

  FlashcardDeckResponse create(CreateFlashcardDeckRequest request);

  FlashcardDeckResponse findById(Integer id);

  void incrementCardCount(Integer deckId);

  void updateStatus(Integer id, UpdateFlashcardDeckStatusRequest request);

  void checkName(CheckFlashcardDeckNameRequest request);

  FlashcardDeck getEntity(Integer id);
}