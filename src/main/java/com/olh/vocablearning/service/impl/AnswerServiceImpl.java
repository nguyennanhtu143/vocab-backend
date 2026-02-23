package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.exercise.request.CreateAnswerRequest;
import com.olh.vocablearning.dto.exercise.response.AnswerResponse;
import com.olh.vocablearning.entity.exercise.Answer;
import com.olh.vocablearning.repository.AnswerRepository;
import com.olh.vocablearning.service.AnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnswerServiceImpl implements AnswerService {
  private final AnswerRepository answerRepository;

  @Override
  public Answer findById(Integer id) {
    return answerRepository.findById(id)
          .orElseThrow(() -> new RuntimeException("Answer not found"));
  }

  @Override
  public Answer save(Answer answer) {
    return answerRepository.save(answer);
  }

  @Override
  public Answer toEntity(Integer questionId, CreateAnswerRequest request) {
    Answer answer = new Answer();
    answer.setQuestionId(questionId);
    answer.setAnswerText(request.getAnswerText());
    answer.setIsCorrect(request.getIsCorrect());
    answer.setOrderIndex(request.getOrderIndex());
    return answer;
  }

  @Override
  public AnswerResponse toResponse(Answer answer) {
    return AnswerResponse.of(
          answer.getId(),
          answer.getQuestionId(),
          answer.getAnswerText(),
          answer.getIsCorrect(),
          answer.getExplanation(),
          answer.getOrderIndex(),
          answer.getCreatedAt()
    );
  }

  @Override
  public List<Answer> findByQuestionId(Integer questionId) {
    return answerRepository.findByQuestionId(questionId);
  }

  @Override
  public void delete(Answer answer) {
    answerRepository.delete(answer);
  }
} 