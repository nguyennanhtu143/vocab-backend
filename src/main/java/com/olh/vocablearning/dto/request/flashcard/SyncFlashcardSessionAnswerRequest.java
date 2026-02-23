package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)

public class SyncFlashcardSessionAnswerRequest {
    @JsonIgnore
    private Long sessionId;
    
    @NotNull
    private Integer flashcardId;
    
    @NotNull
    private Boolean isCorrect;
    
    @NotNull
    private Integer answerTime;
} 