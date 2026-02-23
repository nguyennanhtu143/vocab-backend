package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionRequest;
import com.olh.vocablearning.dto.request.flashcard.SyncFlashcardSessionRequest;
import com.olh.vocablearning.dto.request.flashcard.SyncFlashcardSessionsRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardSessionRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionResponse;
import com.olh.vocablearning.dto.response.flashcard.SyncFlashcardSessionResponse;
import com.olh.vocablearning.dto.response.flashcard.SyncFlashcardSessionsResponse;
import com.olh.vocablearning.facade.FlashcardSessionSyncFacadeService;
import com.olh.vocablearning.service.FlashcardSessionCardService;
import com.olh.vocablearning.service.FlashcardSessionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardSessionSyncFacadeServiceImpl implements FlashcardSessionSyncFacadeService {

    private final FlashcardSessionService flashcardSessionService;
    private final FlashcardSessionCardService flashcardSessionCardService;

    @Override
    @Transactional
    public SyncFlashcardSessionsResponse syncSessions(SyncFlashcardSessionsRequest request) {
        log.info("(syncSessions) request: {}", request);

        List<SyncFlashcardSessionResponse> syncedSessions = new ArrayList<>();

        for (SyncFlashcardSessionRequest sessionRequest : request.getSessions()) {
            // Create or update session
            FlashcardSessionResponse sessionResponse = createOrUpdateSession(sessionRequest);
            
            // Create session cards
            createSessionCards(sessionRequest, sessionResponse.getId());

            // Add to response
            syncedSessions.add(mapToSyncResponse(sessionResponse));
        }

        return SyncFlashcardSessionsResponse.builder()
                .sessions(syncedSessions)
                .build();
    }

    private FlashcardSessionResponse createOrUpdateSession(SyncFlashcardSessionRequest request) {
        // Create new session request
        CreateFlashcardSessionRequest createRequest = CreateFlashcardSessionRequest.builder()
                .deckId(request.getDeckId())
                .estimatedTimeMinutes(request.getEstimatedTimeMinutes())
                .build();

        // Create new session
        FlashcardSessionResponse session = flashcardSessionService.createSession(request.getUserId(), createRequest);

        // Update session with sync data
        UpdateFlashcardSessionRequest updateRequest = UpdateFlashcardSessionRequest.builder()
                .cardsStudied(request.getCardsStudied())
                .cardsCorrect(request.getCardsCorrect())
                .isPaused(request.getIsPaused())
                .status(request.getStatus())
                .build();

        return flashcardSessionService.updateSession(request.getUserId(), session.getId(), updateRequest);
    }

    private void createSessionCards(SyncFlashcardSessionRequest sessionRequest, Integer sessionId) {
        List<CreateFlashcardSessionCardRequest> cardRequests = sessionRequest.getAnswers().stream()
                .map(answer -> CreateFlashcardSessionCardRequest.builder()
                        .sessionId(sessionId)
                        .flashcardId(answer.getFlashcardId())
                        .isCorrect(answer.getIsCorrect())
                        .answerTime(answer.getAnswerTime())
                        .build())
                .toList();

        flashcardSessionCardService.createBatch(cardRequests);
    }

    private SyncFlashcardSessionResponse mapToSyncResponse(FlashcardSessionResponse session) {
        return SyncFlashcardSessionResponse.builder()
                .sessionId(session.getId())
                .deckId(session.getDeckId())
                .cardsStudied(session.getCardsStudied())
                .cardsCorrect(session.getCardsCorrect())
                .estimatedTimeMinutes(session.getEstimatedTimeMinutes())
                .isPaused(session.getIsPaused())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .build();
    }
} 