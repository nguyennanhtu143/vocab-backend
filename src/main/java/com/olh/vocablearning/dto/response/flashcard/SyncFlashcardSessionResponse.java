package com.olh.vocablearning.dto.response.flashcard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncFlashcardSessionResponse {
    private Integer sessionId;
    private Integer deckId;
    private Integer cardsStudied;
    private Integer cardsCorrect;
    private Integer estimatedTimeMinutes;
    private Boolean isPaused;
    private Long startTime;
    private Long endTime;
} 