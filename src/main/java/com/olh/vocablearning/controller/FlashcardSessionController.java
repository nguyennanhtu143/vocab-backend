package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionRequest;
import com.olh.vocablearning.dto.request.flashcard.SyncFlashcardSessionsRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardSessionRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionResponse;
import com.olh.vocablearning.dto.response.flashcard.SyncFlashcardSessionsResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardSession;
import com.olh.vocablearning.facade.FlashcardSessionSyncFacadeService;
import com.olh.vocablearning.service.FlashcardSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-sessions")
@RequiredArgsConstructor
public class FlashcardSessionController {

  private final FlashcardSessionService flashcardSessionService;
  private final FlashcardSessionSyncFacadeService flashcardSessionSyncFacadeService;

  @PostMapping
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSessionResponse> createSession(
        @RequestParam("userId") Integer userId,
        @Valid @RequestBody CreateFlashcardSessionRequest request) {
    log.info("(createSession) userId: {}, request: {}", userId, request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionService.createSession(userId, request));
  }

  @PutMapping("/{sessionId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSessionResponse> updateSession(
        @RequestParam("userId") Integer userId,
        @PathVariable Integer sessionId,
        @Valid @RequestBody UpdateFlashcardSessionRequest request) {
    log.info("(updateSession) userId: {}, sessionId: {}, request: {}", userId, sessionId, request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionService.updateSession(userId, sessionId, request));
  }

  @GetMapping("/{sessionId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSessionResponse> getSession(
        @RequestParam("userId") Integer userId,
        @PathVariable Integer sessionId) {
    log.info("(getSession) userId: {}, sessionId: {}", userId, sessionId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionService.getSession(userId, sessionId));
  }

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardSessionResponse>> getUserSessions(
        @RequestParam("userId") Integer userId) {
    log.info("(getUserSessions) userId: {}", userId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionService.getUserSessions(userId));
  }

  @GetMapping("/status/{status}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardSessionResponse>> getUserSessionsByStatus(
        @RequestParam("userId") Integer userId,
        @PathVariable FlashcardSession.SessionStatus status) {
    log.info("(getUserSessionsByStatus) userId: {}, status: {}", userId, status);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionService.getUserSessionsByStatus(userId, status));
  }

  @DeleteMapping("/{sessionId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> deleteSession(
        @RequestParam("userId") Integer userId,
        @PathVariable Integer sessionId) {
    log.info("(deleteSession) userId: {}, sessionId: {}", userId, sessionId);

    flashcardSessionService.deleteSession(userId, sessionId);

    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @PostMapping("/sync")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<SyncFlashcardSessionsResponse> syncSessions(
        @Valid @RequestBody SyncFlashcardSessionsRequest request) {
    log.info("(syncSessions) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionSyncFacadeService.syncSessions(request));
  }
}