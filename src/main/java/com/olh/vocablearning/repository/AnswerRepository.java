package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.exercise.Answer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Integer> {
  List<Answer> findByQuestionId(int questionId);
    List<Answer> findByQuestionId(Integer questionId);
    List<Answer> findByQuestionIdAndIsCorrectTrue(Integer questionId);
}