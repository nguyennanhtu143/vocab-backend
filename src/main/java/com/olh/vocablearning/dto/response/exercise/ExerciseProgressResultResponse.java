package com.olh.vocablearning.dto.response.exercise;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ExerciseProgressResultResponse {
  private Integer resultId;
  private Integer exerciseId;
  private Integer userId;
  private List<ExerciseResultResponse.UserAnswerResponse> answers;

  @Data
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class UserAnswerResponse {
    private Integer questionId;
    private Integer answerId;
    private String userAnswer;
  }
}
