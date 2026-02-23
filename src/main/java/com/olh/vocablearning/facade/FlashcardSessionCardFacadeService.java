package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionCardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FlashcardSessionCardFacadeService {
  FlashcardSessionCardResponse create(CreateFlashcardSessionCardRequest request);
  
  List<FlashcardSessionCardResponse> createBatch(List<CreateFlashcardSessionCardRequest> requests);

  Page<FlashcardSessionCardResponse> findBySessionId(Integer sessionId, Pageable pageable);

  FlashcardSessionCardResponse findById(Integer id);

  void delete(Integer id);
} 