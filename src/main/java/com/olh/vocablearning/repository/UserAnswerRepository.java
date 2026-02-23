package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.exercise.UserAnswer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserAnswerRepository extends JpaRepository<UserAnswer, Integer> {
  List<UserAnswer> findByExerciseResultId(Integer exerciseResultId);
  List<UserAnswer> findByExerciseResultIdIn(List<Integer> exerciseResultIds);
} 