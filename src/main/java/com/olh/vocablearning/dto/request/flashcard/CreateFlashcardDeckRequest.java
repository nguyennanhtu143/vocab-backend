package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotBlank;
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
public class CreateFlashcardDeckRequest {
    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private Integer cardCount;

    private Integer topicId;
    private Integer levelId;
    private String imageUrl;
    private Boolean isPublic;
    private String progressBarColor;

    private List<CreateFlashcardRequest> flashcardRequests;
} 