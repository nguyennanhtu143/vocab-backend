package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.exercise.request.CreateExerciseRequest;
import com.olh.vocablearning.dto.exercise.request.ExerciseFilterRequest;
import com.olh.vocablearning.dto.exercise.request.UpdateExerciseRequest;
import com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest;
import com.olh.vocablearning.dto.exercise.response.ExerciseResponse;
import com.olh.vocablearning.dto.exercise.response.ExerciseStatisticsResponse;
import com.olh.vocablearning.dto.exercise.response.AIGenerateExerciseResponse;
import com.olh.vocablearning.dto.exercise.response.QuestionResponse;
import com.olh.vocablearning.dto.response.exercise.AnswerProgressResponse;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.List;
import java.util.Map;

public interface ExerciseFacadeService {
    ExerciseResponse createExercise(String request, Map<String, MultipartFile> images, Map<String, MultipartFile> audios);
    PageResponse<ExerciseResponse> findByFilters(ExerciseFilterRequest request, int page, int size);
    ExerciseResponse updateExercise(Integer id, MultipartHttpServletRequest multipartRequest);
    void deleteExercise(Integer id);
    List<ExerciseResponse> importExercises(MultipartFile file);
    byte[] exportExercises(List<Integer> exerciseIds);
    ExerciseResponse getExerciseDetail(Integer id);
    ExerciseStatisticsResponse getStatistics();
    List<AnswerProgressResponse> getAnswerProgressByUser(Integer userId);
    
    // AI Generation methods
    AIGenerateExerciseResponse generateExerciseWithAI(AIGenerateExerciseRequest request);
    ExerciseResponse saveAIGeneratedExercise(AIGenerateExerciseResponse aiResponse);
    
    // Many-to-many relationship methods
    ExerciseResponse createExerciseWithManyToMany(String request, Map<String, MultipartFile> images, Map<String, MultipartFile> audios);
    ExerciseResponse updateExerciseWithManyToMany(Integer id, MultipartHttpServletRequest multipartRequest);
    
    // Additional many-to-many relationship methods
    PageResponse<ExerciseResponse> findByFiltersWithManyToMany(ExerciseFilterRequest request, int page, int size);
    ExerciseResponse getExerciseDetailWithManyToMany(Integer id);

    void deleteExerciseManyToMany(Integer id);
    
    // Question management methods
    List<QuestionResponse> getAllQuestions();
} 