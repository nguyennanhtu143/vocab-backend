package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.flashcard.FlashcardSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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

public class SyncFlashcardSessionRequest {
    @NotNull
    private Integer deckId;
    
    @NotNull
    private FlashcardSession.SessionStatus status;
    
    @NotNull
    private Integer cardsStudied;
    
    @NotNull
    private Integer cardsCorrect;
    
    @NotNull
    private Boolean isPaused;
    
    @NotNull
    private Integer userId;
    
    @NotNull
    private Integer estimatedTimeMinutes;
    
    @NotNull
    private Long startTime;

    @Valid
    @NotEmpty
    private List<SyncFlashcardSessionAnswerRequest> answers;
} 