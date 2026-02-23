package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.flashcard.CheckFlashcardDeckNameRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardDeckRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardDeckStatusRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.dto.response.LevelResponse;
import com.olh.vocablearning.dto.response.flashcard.FlashcardResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.facade.FlashcardDeckFacadeService;
import com.olh.vocablearning.service.FlashcardDeckService;
import com.olh.vocablearning.service.FlashcardService;
import com.olh.vocablearning.service.LevelService;
import com.olh.vocablearning.service.TopicService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardDeckFacadeServiceImpl implements FlashcardDeckFacadeService {
  private final FlashcardDeckService flashcardDeckService;
  private final TopicService topicService;
  private final LevelService levelService;
  private final FlashcardService flashcardService;

  @Override
  public Page<FlashcardDeckResponse> findAll(Pageable pageable) {
    log.info("(findAll) pageable: {}", pageable);

    Integer userId = getCurrentUserId();

    Page<FlashcardDeckResponse> decks = flashcardDeckService.findAll(userId, FlashcardDeck.FlashcardDeckStatus.ACTIVE, pageable);

    decks.forEach(this::enrichWithTopicAndLevel);

    return decks;
  }

  @Override
  public Page<FlashcardDeckResponse> findAllDetail(Pageable pageable) {
    log.info("(findAllDetail) pageable: {}", pageable);

    Integer userId = getCurrentUserId();

    Page<FlashcardDeckResponse> decks = flashcardDeckService.findAll(userId, FlashcardDeck.FlashcardDeckStatus.ACTIVE, pageable);

    decks.forEach(this::enrichWithTopicAndLevel);


    return decks;
  }

  @Override
  public FlashcardDeckResponse findById(Integer id) {
    log.info("(findById) id: {}", id);
    FlashcardDeckResponse deck = flashcardDeckService.findById(id);

    enrichWithTopicAndLevel(deck);

    return deck;
  }

  @Override
  @Transactional
  public FlashcardDeckResponse create(CreateFlashcardDeckRequest request) {
    log.info("(create) request: {}", request);

    // Set card_count based on the number of flashcards
    int cardCount = request.getFlashcardRequests() != null ? request.getFlashcardRequests().size() : 0;
    request.setCardCount(cardCount);

    // Create flashcard deck first
    FlashcardDeckResponse deck = flashcardDeckService.create(request);

    // Create flashcards if provided
    if (request.getFlashcardRequests() != null && !request.getFlashcardRequests().isEmpty()) {
      int orderIndex = 0;
      for (CreateFlashcardRequest flashcardRequest : request.getFlashcardRequests()) {
        flashcardRequest.setDeckId(deck.getId());
        flashcardService.create(flashcardRequest, orderIndex++);
      }
    }

    enrichWithTopicAndLevel(deck);

    return deck;
  }

  @Override
  @Transactional
  public void updateStatus(Integer id, UpdateFlashcardDeckStatusRequest request) {
    log.info("(updateStatus) id: {}, request: {}", id, request);

    flashcardDeckService.updateStatus(id, request);
  }

  @Override
  public void checkName(CheckFlashcardDeckNameRequest request) {
    log.info("(checkName) request: {}", request);

    flashcardDeckService.checkName(request);
  }

  private void enrichWithTopicAndLevel(FlashcardDeckResponse deck) {
    if (deck.getTopicId() != null) {
      topicService.findById(deck.getTopicId())
            .ifPresent(topic -> deck.setTopicResponse(TopicResponse.builder()
                  .id(topic.getId())
                  .name(topic.getName())
                  .description(topic.getDescription())
                  .build()));
    }
    if (deck.getLevelId() != null) {
      levelService.findById(deck.getLevelId())
            .ifPresent(level -> deck.setLevelResponse(LevelResponse.builder()
                  .id(level.getId())
                  .name(level.getName())
                  .description(level.getDescription())
                  .build()));
    }

    List<FlashcardResponse> flashcards = flashcardService.findByDeckId(deck.getId(), Pageable.unpaged()).getContent();
    deck.setFlashcards(flashcards);
  }
}
