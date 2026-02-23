package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.exercise.request.CreateQuestionRequest;
import com.olh.vocablearning.dto.exercise.response.QuestionResponse;
import com.olh.vocablearning.entity.exercise.Question;

import java.util.List;

public interface QuestionService {
    Question findById(Integer id);
    Question save(Question question);
    Question toEntity(Integer exerciseId, CreateQuestionRequest request);
    QuestionResponse toResponse(Question question);
    List<Question> findByExerciseId(Integer exerciseId);
    List<Question> findByIds(List<Integer> questionIds);
    void delete(Question question);
    List<Question> findAll();
}