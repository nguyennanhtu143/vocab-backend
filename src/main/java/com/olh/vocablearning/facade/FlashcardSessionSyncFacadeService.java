package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.flashcard.SyncFlashcardSessionsRequest;
import com.olh.vocablearning.dto.response.flashcard.SyncFlashcardSessionsResponse;

public interface FlashcardSessionSyncFacadeService {
    SyncFlashcardSessionsResponse syncSessions(SyncFlashcardSessionsRequest request);
} 