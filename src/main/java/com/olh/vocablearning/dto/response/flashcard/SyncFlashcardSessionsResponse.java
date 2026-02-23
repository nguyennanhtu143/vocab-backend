package com.olh.vocablearning.dto.response.flashcard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncFlashcardSessionsResponse {
    private List<SyncFlashcardSessionResponse> sessions;
} 