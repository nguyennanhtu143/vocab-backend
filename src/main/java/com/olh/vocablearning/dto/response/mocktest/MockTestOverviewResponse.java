package com.olh.vocablearning.dto.response.mocktest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MockTestOverviewResponse {
  /**
   * Tổng số bài kiểm tra đã hoàn thành
   */
  private Long completedTests;

  /**
   * Điểm trung bình (tính theo phần trăm)
   */
  private Double averageScore;

  /**
   * Trung bình số câu đúng trên tổng số câu (ví dụ: 4.5/15)
   */
  private Double averageCorrectAnswers;

  /**
   * Thời gian trung bình để hoàn thành bài kiểm tra (tính theo giây)
   */
  private Double averageCompletionTimeSeconds;
}