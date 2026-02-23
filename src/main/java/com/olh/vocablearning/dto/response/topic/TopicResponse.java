package com.olh.vocablearning.dto.response.topic;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TopicResponse {
  private Integer id;
  private String name;
  private String description;
  private String imageUrl;
  private Integer orderIndex;
  private Boolean isActive;
  private Long wordCount;
  private Long updatedBy;
  private Long updatedAt;
  private List<String> vocabularies;

  public TopicResponse(
        Integer id, String name, String description, String imageUrl, Integer orderIndex, Boolean isActive,
        Long wordCount, Long updatedBy, Long updatedAt
  ) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.imageUrl = imageUrl;
    this.orderIndex = orderIndex;
    this.isActive = isActive;
    this.wordCount = wordCount;
    this.updatedBy = updatedBy;
    this.updatedAt = updatedAt;
  }
}