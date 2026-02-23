package com.olh.vocablearning.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordTypeResponse {
  private Integer id;
  private String name;
  private String displayName;
} 