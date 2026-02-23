package com.olh.vocablearning.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import static com.olh.vocablearning.constants.CommonConstants.DEFAULT_PAGE;
import static com.olh.vocablearning.constants.CommonConstants.DEFAULT_PAGE_SIZE;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class VocabularyFilterRequest {
  private String keyword;
  private List<Integer> topicIds;
  private List<Integer> levelIds;
  private Boolean favoritesOnly;
  private String sort;
  private Integer page = DEFAULT_PAGE;
  private Integer size = DEFAULT_PAGE_SIZE;

  @JsonIgnore
  private Integer userId;
  @JsonIgnore
  private Boolean exactMatch = false;
  @JsonIgnore
  private Boolean prefixMatch = false;
  @JsonIgnore
  private Boolean ngramMatch = false;
}
