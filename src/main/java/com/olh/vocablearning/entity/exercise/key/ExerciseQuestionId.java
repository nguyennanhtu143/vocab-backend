package com.olh.vocablearning.entity.exercise.key;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@AllArgsConstructor(staticName = "of")
@NoArgsConstructor
@Data
public class ExerciseQuestionId implements Serializable {
  private Integer exerciseId;
  private Integer questionId;
} 