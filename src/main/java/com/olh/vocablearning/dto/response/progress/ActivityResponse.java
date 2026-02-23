package com.olh.vocablearning.dto.response.progress;

import lombok.Data;

import java.util.List;

@Data
public class ActivityResponse {
  private List<ActivityDayResponse> activities;
} 