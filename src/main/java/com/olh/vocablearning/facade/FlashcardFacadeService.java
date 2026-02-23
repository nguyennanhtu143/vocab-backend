package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FlashcardFacadeService {
  FlashcardResponse create(CreateFlashcardRequest request);

  Page<FlashcardResponse> findByDeckId(Integer deckId, Pageable pageable);
}
