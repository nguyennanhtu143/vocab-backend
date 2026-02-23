package com.olh.vocablearning.dto.wordtype;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordTypeDTO {
  private Integer id;
  private String name;
  private String displayName;
}