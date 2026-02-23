package com.olh.vocablearning.dto.request.topic;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.olh.vocablearning.constants.CommonConstants.DEFAULT_PAGE;
import static com.olh.vocablearning.constants.CommonConstants.DEFAULT_PAGE_SIZE;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TopicFilterRequest {
  private String keyword;
  private Integer page = DEFAULT_PAGE;
  private Integer size = DEFAULT_PAGE_SIZE;
}
