package com.olh.vocablearning.repository.custom;


import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VocabularyCustomRepository {
  Page<VocabularyResponse> filter(VocabularyFilterRequest request, Pageable pageable);
}
