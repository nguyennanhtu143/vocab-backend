package com.olh.vocablearning.dto.response.mocktest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.dto.exercise.response.AnswerResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MockTestResultResponse {
  private Integer testSessionId;
  private DifficultEnum selectedDifficulty;
  private TestStatistics statistics;
  private TestAnalysis analysis;
  private List<LearningRecommendation> recommendations;
  private List<QuestionDetail> questionDetails; // Chi tiết từng câu hỏi
  private LocalDateTime completedAt;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class TestStatistics {
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer wrongAnswers;
    private Double accuracyPercentage;
    private Long completionTimeSeconds;
    private Integer timeLimit;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class TestAnalysis {
    private List<QuestionTypeAnalysis> strengthsByType;
    private List<QuestionTypeAnalysis> weaknessesByType;
    private List<QuestionTypeAnalysis> averageByType;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class QuestionTypeAnalysis {
    private String questionType;
    private String questionTypeDisplay;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracyPercentage;
    private String status; // STRENGTH, WEAKNESS, AVERAGE
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class LearningRecommendation {
    private String type;
    private String message;
    private String priority; // HIGH, MEDIUM, LOW
    private String actionable; // Suggestion for user action
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public static class QuestionDetail {
    private Integer questionId;
    private String questionText;
    private String questionType;
    private String questionTypeDisplay;
    private List<String> words; // Danh sách từ cho word_ordering questions
    private String userAnswer; // Câu trả lời của user
    private String correctAnswer; // Đáp án đúng
    private Boolean isCorrect; // Trạng thái đúng/sai
    private Integer answerTimeSeconds; // Thời gian làm bài (giây)
    private String explanation; // Giải thích
    private List<AnswerResponse> availableAnswers; // Các đáp án có sẵn cho multiple_choice
    private Integer orderIndex; // Thứ tự câu hỏi
    private String difficulty; // Độ khó
    private String imageUrl; // Hình ảnh câu hỏi (nếu có)
    private String audioUrl; // Audio câu hỏi (nếu có)
  }
} 