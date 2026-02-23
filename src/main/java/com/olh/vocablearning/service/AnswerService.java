package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.exercise.request.CreateAnswerRequest;
import com.olh.vocablearning.dto.exercise.response.AnswerResponse;
import com.olh.vocablearning.entity.exercise.Answer;

import java.util.List;

public interface AnswerService {
    Answer findById(Integer id);
    Answer save(Answer answer);
    Answer toEntity(Integer questionId, CreateAnswerRequest request);
    AnswerResponse toResponse(Answer answer);
    List<Answer> findByQuestionId(Integer questionId);
    void delete(Answer answer);
}