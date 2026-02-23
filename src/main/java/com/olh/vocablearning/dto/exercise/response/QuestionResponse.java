package com.olh.vocablearning.dto.exercise.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class QuestionResponse {
  private Integer id;
  private Integer exerciseId;
  private String questionText;
  private String questionType;
  private String explanation;
  private String difficulty;
  private Integer orderIndex;
  private String imageUrl;
  private String audioUrl;
  private List<String> words; // Danh sách từ cho word_ordering questions
  private Long createdAt;
  private List<AnswerResponse> answers;
} 