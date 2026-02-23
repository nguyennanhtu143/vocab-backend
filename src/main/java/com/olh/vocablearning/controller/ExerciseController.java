package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.exercise.request.ExerciseFilterRequest;
import com.olh.vocablearning.dto.exercise.response.ExerciseResponse;
import com.olh.vocablearning.dto.exercise.response.ExerciseStatisticsResponse;
import com.olh.vocablearning.dto.request.exercise.ExerciseSubmitRequest;
import com.olh.vocablearning.dto.response.exercise.ExerciseGetResponse;
import com.olh.vocablearning.dto.response.exercise.ExerciseResultResponse;
import com.olh.vocablearning.dto.response.exercise.AnswerProgressResponse;
import com.olh.vocablearning.facade.ExerciseFacadeService;
import com.olh.vocablearning.service.ExerciseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;
import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@RestController
@RequestMapping("/api/v1/exercises")
@RequiredArgsConstructor
@Slf4j
public class ExerciseController {
  private final ExerciseService exerciseService;

  private final ExerciseFacadeService exerciseFacadeService;

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public GeneralResponse<ExerciseResponse> createExercise(
        MultipartHttpServletRequest request
  ) {
    log.info("Create exercise with request: {}", request);

    // Lấy JSON từ request
    String requestJson = request.getParameter("request");

    // Lấy tất cả file và lọc thành Map cho images và audios
    Map<String, MultipartFile> images = new HashMap<>();
    Map<String, MultipartFile> audios = new HashMap<>();

    request.getFileMap().forEach((key, file) -> {
      if (key.startsWith("images[")) {
        images.put(key, file);
      } else if (key.startsWith("audios[")) {
        audios.put(key, file);
      }
    });

    log.info("Received images: {}", images.keySet());
    log.info("Received audios: {}", audios.keySet());

    return GeneralResponse.ofCreated(
          SUCCESS,
          exerciseFacadeService.createExercise(requestJson, images, audios)
    );
  }

  @GetMapping("/user-site")
  public GeneralResponse<Page<ExerciseGetResponse>> getExercises(
        @RequestParam(defaultValue = "0") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(name = "topic_id", required = false) Integer topicId,
        @RequestParam(name = "level_id", required = false) Integer levelId,
        @RequestParam(name = "title", required = false) String title

  ) {
    PageRequest pageRequest = PageRequest.of(page, size);
    com.olh.vocablearning.dto.request.exercise.ExerciseFilterRequest filter = com.olh.vocablearning.dto.request.exercise.ExerciseFilterRequest.builder()
          .topicId(topicId)
          .levelId(levelId)
          .title(title)
          .build();
    return GeneralResponse.ofSuccess(SUCCESS,
          exerciseService.getExercises(filter, pageRequest));
  }

  @GetMapping("/user-site/{exerciseId}")
  public GeneralResponse<ExerciseGetResponse> getExerciseById(@PathVariable Long exerciseId) {
    return GeneralResponse.ofSuccess(SUCCESS, exerciseService.getExerciseById(exerciseId));
  }

  @PostMapping("/{exerciseId}/start")
  public GeneralResponse<ExerciseResultResponse> startExercise(
        @PathVariable Long exerciseId) {
    Integer userId = getCurrentUserId();
    return GeneralResponse.ofSuccess(SUCCESS, exerciseService.startExercise(exerciseId, userId));
  }

  @PostMapping("/results/{resultId}/submit")
  public GeneralResponse<ExerciseResultResponse> submitExercise(
        @PathVariable Integer resultId,
        @RequestBody ExerciseSubmitRequest request) {
    return GeneralResponse.ofSuccess(SUCCESS, exerciseService.submitExercise(resultId, request));
  }

  @PostMapping("/results/{resultId}/save-progress")
  public GeneralResponse<List<ExerciseResultResponse.UserAnswerResponse>> saveExerciseProgress(
        @PathVariable Integer resultId,
        @RequestBody ExerciseSubmitRequest request) {
    return GeneralResponse.ofSuccess(SUCCESS, exerciseService.saveExercise(resultId, request));
  }

  @GetMapping("/results/{resultId}")
  public GeneralResponse<ExerciseResultResponse> getExerciseResult(@PathVariable Integer resultId) {
    return GeneralResponse.ofSuccess(SUCCESS, exerciseService.getExerciseResult(resultId));
  }


  @GetMapping
  public GeneralResponse<PageResponse<ExerciseResponse>> findByFilters(
        @RequestParam(required = false) Integer topicId,
        @RequestParam(required = false) Integer levelId,
        @RequestParam(required = false) Integer exerciseTypeId,
        @RequestParam(required = false) String searchText,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
    log.info("Find exercises by filters - topicId: {}, levelId: {}, exerciseTypeId: {}, searchText: {}, page: {}, size: {}",
          topicId, levelId, exerciseTypeId, searchText, page, size);

    ExerciseFilterRequest filterRequest = new ExerciseFilterRequest();
    filterRequest.setTopicId(topicId);
    filterRequest.setLevelId(levelId);
    filterRequest.setExerciseTypeId(exerciseTypeId);
    filterRequest.setSearchText(searchText);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.findByFilters(filterRequest, page, size)
    );
  }

  @PutMapping("/{id}")
  public GeneralResponse<ExerciseResponse> updateExercise(
        @PathVariable Integer id,
        MultipartHttpServletRequest request
  ) {
    log.info("Update exercise with id: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.updateExercise(id, request)
    );
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public GeneralResponse<Void> deleteExercise(@PathVariable Integer id) {
    log.info("Delete exercise with id: {}", id);

    exerciseFacadeService.deleteExercise(id);
    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public GeneralResponse<List<com.olh.vocablearning.dto.exercise.response.ExerciseResponse>> importExercises(
        @RequestParam("file") MultipartFile file) {
    log.info("Import exercises from file: {}", file.getOriginalFilename());

    return GeneralResponse.ofCreated(
          SUCCESS,
          exerciseFacadeService.importExercises(file)
    );
  }

  @GetMapping(value = "/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ResponseEntity<byte[]> exportExercises(@RequestParam List<Integer> exerciseIds) {
    log.info("Export exercises with ids: {}", exerciseIds);

    byte[] excelBytes = exerciseFacadeService.exportExercises(exerciseIds);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.parseMediaType(
          "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    headers.setContentDispositionFormData("attachment", "exercises.xlsx");

    return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
  }

  @GetMapping("/{id}")
  public GeneralResponse<com.olh.vocablearning.dto.exercise.response.ExerciseResponse> getExerciseDetail(
        @PathVariable Integer id) {
    log.info("Get exercise detail with id: {}", id);
    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.getExerciseDetail(id)
    );
  }

  @GetMapping("/statistics")
  public GeneralResponse<ExerciseStatisticsResponse> getStatistics() {
    log.info("Get exercise statistics");
    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.getStatistics()
    );
  }

  @GetMapping("/answer-progress")
  public GeneralResponse<List<AnswerProgressResponse>> getAnswerProgress() {
    Integer userId = getCurrentUserId();
    return GeneralResponse.ofSuccess(SUCCESS,
        exerciseFacadeService.getAnswerProgressByUser(userId));
  }

  // AI Generation endpoints
  @PostMapping("/generate-ai")
  public GeneralResponse<com.olh.vocablearning.dto.exercise.response.AIGenerateExerciseResponse> generateExerciseWithAI(
        @RequestBody com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest request) {
    log.info("Generate exercise with AI request: {}", request);
    
    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.generateExerciseWithAI(request)
    );
  }

  @PostMapping("/save-ai-exercise")
  public GeneralResponse<com.olh.vocablearning.dto.exercise.response.ExerciseResponse> saveAIGeneratedExercise(
        @RequestBody com.olh.vocablearning.dto.exercise.response.AIGenerateExerciseResponse aiResponse) {
    log.info("Save AI generated exercise: {}", aiResponse.getTitle());
    
    return GeneralResponse.ofCreated(
          SUCCESS,
          exerciseFacadeService.saveAIGeneratedExercise(aiResponse)
    );
  }
} 