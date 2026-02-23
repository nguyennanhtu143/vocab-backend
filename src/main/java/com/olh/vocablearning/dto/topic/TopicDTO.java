package com.olh.vocablearning.dto.topic;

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
public class TopicDTO {
  private Integer id;
  private String name;
  private String description;
  private String imageUrl;
  private Integer orderIndex;
  private Boolean isActive;

  public static TopicDTO of(Integer id, String name) {
    return TopicDTO.builder()
          .id(id)
          .name(name)
          .build();
  }
}
