package com.olh.vocablearning.dto.request.progress;

import lombok.Data;

@Data
public class ActivityFilterRequest {
  private Integer month; // 1-12
  private Integer year;
} 