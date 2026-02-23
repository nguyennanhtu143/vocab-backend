package com.olh.vocablearning.dto.response.mocktest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.constants.DifficultEnum;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
@Builder
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MockTestHistoryResponse {
  private Integer id;
  private DifficultEnum selectedDifficulty;
  private Integer totalQuestions;
  private Long correctAnswers;
  private Double accuracyPercentage;
  private Long completionTimeSeconds;
  private String status; // COMPLETED, IN_PROGRESS, ABANDONED
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private LocalDateTime createdAt;

  // Constructor for HQL query with timestamp conversion
  public MockTestHistoryResponse(
        Integer id,
        DifficultEnum selectedDifficulty,
        Integer totalQuestions,
        Long correctAnswers,
        Double accuracyPercentage,
        Long completionTimeSeconds,
        String status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Long createdAtTimestamp) {
    this.id = id;
    this.selectedDifficulty = selectedDifficulty;
    this.totalQuestions = totalQuestions;
    this.correctAnswers = correctAnswers;
    this.accuracyPercentage = accuracyPercentage;
    this.completionTimeSeconds = completionTimeSeconds;
    this.status = status;
    this.startTime = startTime;
    this.endTime = endTime;
    // Convert timestamp (milliseconds) to LocalDateTime
    this.createdAt = createdAtTimestamp != null
          ? LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtTimestamp), ZoneId.systemDefault())
          : null;
  }

  // All args constructor for other uses
  public MockTestHistoryResponse(
        Integer id,
        DifficultEnum selectedDifficulty,
        Integer totalQuestions,
        Long correctAnswers,
        Double accuracyPercentage,
        Long completionTimeSeconds,
        String status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime createdAt) {
    this.id = id;
    this.selectedDifficulty = selectedDifficulty;
    this.totalQuestions = totalQuestions;
    this.correctAnswers = correctAnswers;
    this.accuracyPercentage = accuracyPercentage;
    this.completionTimeSeconds = completionTimeSeconds;
    this.status = status;
    this.startTime = startTime;
    this.endTime = endTime;
    this.createdAt = createdAt;
  }
}