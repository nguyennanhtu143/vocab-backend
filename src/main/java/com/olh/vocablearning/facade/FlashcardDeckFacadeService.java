package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.flashcard.CheckFlashcardDeckNameRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardDeckRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardDeckStatusRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FlashcardDeckFacadeService {
  Page<FlashcardDeckResponse> findAll(Pageable pageable);

  Page<FlashcardDeckResponse> findAllDetail(Pageable pageable);

  FlashcardDeckResponse findById(Integer id);

  FlashcardDeckResponse create(CreateFlashcardDeckRequest request);

  void updateStatus(Integer id, UpdateFlashcardDeckStatusRequest request);

  void checkName(CheckFlashcardDeckNameRequest request);
}
