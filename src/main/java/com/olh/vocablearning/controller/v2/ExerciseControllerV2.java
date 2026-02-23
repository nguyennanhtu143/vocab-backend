package com.olh.vocablearning.controller.v2;


import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.exercise.request.ExerciseFilterRequest;
import com.olh.vocablearning.dto.exercise.response.ExerciseResponse;
import com.olh.vocablearning.dto.exercise.response.QuestionResponse;

import com.olh.vocablearning.facade.ExerciseFacadeService;
import com.olh.vocablearning.service.ExerciseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;


@RestController
@RequestMapping("/api/v2/exercises")
@RequiredArgsConstructor
@Slf4j
public class ExerciseControllerV2 {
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
          exerciseFacadeService.createExerciseWithManyToMany(requestJson, images, audios)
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
          exerciseFacadeService.updateExerciseWithManyToMany(id, request)
    );
  }

  // ==================== MANY-TO-MANY RELATIONSHIP APIs ====================

//  @GetMapping
//  public GeneralResponse<PageResponse<ExerciseResponse>> getExercisesWithManyToMany(
//        @RequestParam(required = false) Integer topicId,
//        @RequestParam(required = false) Integer levelId,
//        @RequestParam(required = false) Integer exerciseTypeId,
//        @RequestParam(required = false) String searchText,
//        @RequestParam(defaultValue = "0") int page,
//        @RequestParam(defaultValue = "10") int size) {
//    log.info("Find exercises with many-to-many relationship - topicId: {}, levelId: {}, exerciseTypeId: {}, searchText: {}, page: {}, size: {}",
//          topicId, levelId, exerciseTypeId, searchText, page, size);
//
//    ExerciseFilterRequest filterRequest = new ExerciseFilterRequest();
//    filterRequest.setTopicId(topicId);
//    filterRequest.setLevelId(levelId);
//    filterRequest.setExerciseTypeId(exerciseTypeId);
//    filterRequest.setSearchText(searchText);
//
//    return GeneralResponse.ofSuccess(
//          SUCCESS,
//          exerciseFacadeService.findByFiltersWithManyToMany(filterRequest, page, size)
//    );
//  }

  @GetMapping("/{id}")
  public GeneralResponse<ExerciseResponse> getExerciseDetailWithManyToMany(@PathVariable Integer id) {
    log.info("Get exercise detail with many-to-many relationship, id: {}", id);
    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.getExerciseDetailWithManyToMany(id)
    );
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public GeneralResponse<Void> deleteExercise(@PathVariable Integer id) {
    log.info("Delete exercise with id: {}", id);

    exerciseFacadeService.deleteExerciseManyToMany(id);
    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @GetMapping("/questions")
  public GeneralResponse<List<QuestionResponse>> getAllQuestions() {
    log.info("Get all questions in the system");
    return GeneralResponse.ofSuccess(
          SUCCESS,
          exerciseFacadeService.getAllQuestions()
    );
  }

}
