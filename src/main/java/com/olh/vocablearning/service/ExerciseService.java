package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.exercise.request.CreateExerciseRequest;
import com.olh.vocablearning.dto.exercise.response.ExerciseResponse;
import com.olh.vocablearning.entity.exercise.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.olh.vocablearning.dto.request.exercise.ExerciseFilterRequest;
import com.olh.vocablearning.dto.request.exercise.ExerciseSubmitRequest;
import com.olh.vocablearning.dto.response.exercise.ExerciseGetResponse;
import com.olh.vocablearning.dto.response.exercise.ExerciseResultResponse;
import com.olh.vocablearning.dto.response.exercise.ExerciseResultResponse.UserAnswerResponse;
import com.olh.vocablearning.dto.response.exercise.AnswerProgressResponse;
import java.util.List;

public interface ExerciseService {
    Page<ExerciseGetResponse> getExercises(ExerciseFilterRequest filter, Pageable pageable);
    ExerciseGetResponse getExerciseById(Long exerciseId);
    ExerciseResultResponse startExercise(Long exerciseId, Integer userId);
    ExerciseResultResponse submitExercise(Integer resultId, ExerciseSubmitRequest request);
    ExerciseResultResponse getExerciseResult(Integer resultId);
    List<UserAnswerResponse> saveExercise(Integer resultId, ExerciseSubmitRequest request);


    Exercise findById(Long id);
    Exercise save(Exercise exercise);
    Exercise toEntity(CreateExerciseRequest request);
    ExerciseResponse toResponse(Exercise exercise);
    Page<Exercise> findByFilters(Integer topicId, Integer levelId, Integer exerciseTypeId, String searchText, Pageable pageable);
    void delete(Long id);
    Long count();

    List<AnswerProgressResponse> getAnswerProgressByUser(Integer userId);
}