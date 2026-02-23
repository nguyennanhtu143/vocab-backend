package com.olh.vocablearning.entity.exercise;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.olh.vocablearning.entity.exercise.key.ExerciseQuestionId;

@Data
@Entity
@AllArgsConstructor(staticName = "of")
@NoArgsConstructor
@Table(name = "exercise_question")
public class ExerciseQuestion {
  @EmbeddedId
  private ExerciseQuestionId id;

  public static ExerciseQuestion from(Integer exerciseId, Integer questionId) {
    return ExerciseQuestion.of(
          ExerciseQuestionId.of(
                exerciseId,
                questionId
          )
    );
  }
} 