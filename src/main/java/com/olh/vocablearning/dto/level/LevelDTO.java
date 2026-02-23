package com.olh.vocablearning.dto.level;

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
public class LevelDTO {
  private Integer id;
  private String name;
  private String description;
  private Integer minScore;
  private Integer maxScore;

  public static LevelDTO of(Integer id, String name) {
    return LevelDTO.builder()
          .id(id)
          .name(name)
          .build();
  }
}
