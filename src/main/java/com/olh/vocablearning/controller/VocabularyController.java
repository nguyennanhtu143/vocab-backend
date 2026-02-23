package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.BatchVocabularyUpdateRequest;
import com.olh.vocablearning.dto.request.VocabularyCreationRequest;
import com.olh.vocablearning.dto.request.VocabularyFavoriteRequest;
import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.request.VocabularyNoteRequest;
import com.olh.vocablearning.dto.response.ImportVocabularyResponse;
import com.olh.vocablearning.dto.response.VocabularyFavoriteResponse;
import com.olh.vocablearning.dto.response.VocabularyNoteResponse;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import com.olh.vocablearning.facade.VocabularyFacadeService;
import com.olh.vocablearning.service.VocabularyServiceTemporaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/vocabularies")
@RequiredArgsConstructor
public class VocabularyController {
  private final VocabularyFacadeService vocabularyFacadeService;
  private final VocabularyServiceTemporaryService vocabularyServiceTemporaryService;

  @PostMapping("/favorites")
  public GeneralResponse<VocabularyFavoriteResponse> toggleFavorite(
        @Valid @RequestBody VocabularyFavoriteRequest request
  ) {
    log.info("(toggleFavorite) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.toggleFavorite(request)
    );
  }

  @PostMapping("/note")
  public GeneralResponse<VocabularyNoteResponse> saveVocabularyNote(
        @Valid @RequestBody VocabularyNoteRequest request
  ) {
    log.info("(saveVocabularyNote) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.saveNote(request)
    );
  }

  @GetMapping("/{id}")
  public GeneralResponse<VocabularyResponse> getVocabularyDetail(@PathVariable Integer id) {
    log.info("(getVocabularyDetail) request: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.get(id)
    );
  }

  @PostMapping("/filter")
  public GeneralResponse<PageResponse<VocabularyResponse>> filterVocabularies(@RequestBody VocabularyFilterRequest request) {
    log.info("(filterVocabularies) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.filter(request)
    );
  }

  @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public GeneralResponse<ImportVocabularyResponse> importVocabularies(
        @RequestPart("file") MultipartFile file
  ) {
    log.info("(importVocabularies) start");

    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.importFromExcel(file)
    );
  }


  @PostMapping("/batch-update")
  public ResponseEntity<Void> batchUpdateVocabularyDetails(
        @RequestBody BatchVocabularyUpdateRequest batchRequest
  ) {
    vocabularyServiceTemporaryService.batchUpdateVocabularyDetails(batchRequest);

    return ResponseEntity.status(HttpStatus.OK).build();
  }
  
  @PostMapping
  public GeneralResponse<VocabularyResponse> createVocabulary(
        @Valid @RequestBody VocabularyCreationRequest request
  ) {
    log.info("(createVocabulary) request: {}", request);
    
    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.create(request)
    );
  }
  
  @PutMapping("/{id}")
  public GeneralResponse<VocabularyResponse> updateVocabulary(
        @PathVariable Integer id,
        @Valid @RequestBody VocabularyCreationRequest request
  ) {
    log.info("(updateVocabulary) id: {}, request: {}", id, request);
    
    return GeneralResponse.ofSuccess(
          SUCCESS,
          vocabularyFacadeService.update(id, request)
    );
  }
  
  @DeleteMapping("/{id}")
  public GeneralResponse<Void> deleteVocabulary(@PathVariable Integer id) {
    log.info("(deleteVocabulary) id: {}", id);
    
    vocabularyFacadeService.delete(id);
    
    return GeneralResponse.ofSuccess(SUCCESS);
  }
}
