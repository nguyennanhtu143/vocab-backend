package com.olh.vocablearning.dto.response.flashcard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.response.LevelResponse;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.dto.response.user.UserInformationResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class FlashcardDeckResponse {
  private Integer id;
  private String name;
  private String description;
  private Boolean isSystem;
  private Integer topicId;
  private TopicResponse topicResponse;
  private Integer levelId;
  private LevelResponse levelResponse;
  private String imageUrl;
  private Integer cardCount;
  private Boolean isPublic;
  private String progressBarColor;
  private Boolean isActiveSelection;
  private FlashcardDeck.FlashcardDeckStatus status;
  private UserInformationResponse userCreated;
  private List<FlashcardResponse> flashcards;

  public FlashcardDeckResponse(Integer id, String name, String description, Boolean isSystem,
                               Integer topicId, Integer levelId, String imageUrl, Integer cardCount,
                               Boolean isPublic, String progressBarColor, Boolean isActiveSelection, FlashcardDeck.FlashcardDeckStatus status,
                               Long userId, String username, String fullName, String avatarUrl
  ) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.isSystem = isSystem;
    this.topicId = topicId;
    this.levelId = levelId;
    this.imageUrl = imageUrl;
    this.cardCount = cardCount;
    this.isPublic = isPublic;
    this.progressBarColor = progressBarColor;
    this.isActiveSelection = isActiveSelection;
    this.status = status;
    this.userCreated = new UserInformationResponse(userId, username, fullName, avatarUrl);
  }
} 