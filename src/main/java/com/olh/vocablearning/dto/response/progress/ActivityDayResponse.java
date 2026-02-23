package com.olh.vocablearning.dto.response.progress;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ActivityDayResponse {
  private int day;
  private int studyTime; // phút
} 