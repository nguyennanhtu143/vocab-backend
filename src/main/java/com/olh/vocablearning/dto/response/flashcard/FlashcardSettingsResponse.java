package com.olh.vocablearning.dto.response.flashcard;

import com.olh.vocablearning.entity.flashcard.FlashcardSettings.CardFaceOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlashcardSettingsResponse {
    private Integer id;
    private Integer userId;
    private Integer cardsPerSession;
    private CardFaceOrder cardFaceOrder;
    private Boolean autoAudio;
    private Boolean showExamples;
} 