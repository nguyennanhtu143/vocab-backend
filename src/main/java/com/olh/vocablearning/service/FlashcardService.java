package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FlashcardService {
  Page<FlashcardResponse> findByDeckId(Integer deckId, Pageable pageable);

  FlashcardResponse create(CreateFlashcardRequest request, int orderIndex);

  Integer findMaxOrderIndexByDeckId(Integer deckId);
} 