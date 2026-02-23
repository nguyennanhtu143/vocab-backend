package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.VocabularyCreationRequest;
import com.olh.vocablearning.dto.request.VocabularyFavoriteRequest;
import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.request.VocabularyNoteRequest;
import com.olh.vocablearning.dto.response.ImportVocabularyResponse;
import com.olh.vocablearning.dto.response.VocabularyFavoriteResponse;
import com.olh.vocablearning.dto.response.VocabularyNoteResponse;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import org.springframework.web.multipart.MultipartFile;

public interface VocabularyFacadeService {
  VocabularyFavoriteResponse toggleFavorite(VocabularyFavoriteRequest request);

  VocabularyNoteResponse saveNote(VocabularyNoteRequest request);

  VocabularyResponse get(Integer vocabularyId);

  VocabularyResponse create(VocabularyCreationRequest request);

  VocabularyResponse update(VocabularyCreationRequest request);
  
  /**
   * Update a vocabulary with the specified ID
   * @param id the vocabulary ID to update
   * @param request the vocabulary creation request
   * @return the updated vocabulary response
   */
  VocabularyResponse update(Integer id, VocabularyCreationRequest request);

  void delete(Integer vocabularyId);

  PageResponse<VocabularyResponse> filter(VocabularyFilterRequest request);

  ImportVocabularyResponse importFromExcel(MultipartFile file);
}