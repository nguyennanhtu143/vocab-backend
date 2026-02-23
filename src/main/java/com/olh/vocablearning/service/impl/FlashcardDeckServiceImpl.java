package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.flashcard.CheckFlashcardDeckNameRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardDeckRequest;
import com.olh.vocablearning.dto.request.flashcard.UpdateFlashcardDeckStatusRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import com.olh.vocablearning.exception.base.ConflictException;
import com.olh.vocablearning.exception.flashcard.FlashcardDeckForbiddenException;
import com.olh.vocablearning.exception.flashcard.FlashcardDeckNameConflictException;
import com.olh.vocablearning.exception.flashcard.FlashcardDeckNotFoundException;
import com.olh.vocablearning.repository.FlashcardDeckRepository;
import com.olh.vocablearning.service.FlashcardDeckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardDeckServiceImpl implements FlashcardDeckService {

  private final FlashcardDeckRepository flashcardDeckRepository;

  @Override
  public Page<FlashcardDeckResponse> findAll(Integer userId, FlashcardDeck.FlashcardDeckStatus status, Pageable pageable) {
    log.info("(findAll) userId: {}, status: {}, pageable: {}", userId, status, pageable);

    return flashcardDeckRepository.findWithUserInfo(userId, status, pageable);
  }

  @Override
  public Page<FlashcardDeckResponse> getAllPublic(FlashcardDeck.FlashcardDeckStatus status, Pageable pageable) {
    return flashcardDeckRepository.findAllPublic(status, pageable);
  }

  @Override
  @Transactional
  public FlashcardDeckResponse create(CreateFlashcardDeckRequest request) {
    log.info("(create) request: {}", request);

    Integer currentUserId = getCurrentUserId();

    // Check if deck name already exists
    if (flashcardDeckRepository.existsByNameAndCreatedBy(request.getName(), currentUserId)) {
      throw new ConflictException("Deck name already exists");
    }

    FlashcardDeck deck = FlashcardDeck.builder()
          .name(request.getName())
          .description(request.getDescription())
          .cardCount(request.getCardCount())
          .topicId(request.getTopicId())
          .levelId(request.getLevelId())
          .imageUrl(request.getImageUrl())
          .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
          .progressBarColor(request.getProgressBarColor() != null ? request.getProgressBarColor() : "indigo")
          .status(FlashcardDeck.FlashcardDeckStatus.ACTIVE)
          .build();

    deck = flashcardDeckRepository.save(deck);

    return convertToResponse(deck);
  }

  @Override
  @Transactional(readOnly = true)
  public FlashcardDeckResponse findById(Integer id) {
    log.info("(findById) id: {}", id);

    FlashcardDeck deck = flashcardDeckRepository.findById(id)
          .orElseThrow(() -> new FlashcardDeckNotFoundException());

    // TODO: Implement permission check based on your requirements
    // For now, we'll just check if the deck is public
    if (!deck.getIsPublic()) {
      throw new FlashcardDeckForbiddenException();
    }

    return convertToResponse(deck);
  }

  @Override
  @Transactional
  public void incrementCardCount(Integer deckId) {
    log.info("(incrementCardCount) deckId: {}", deckId);

    FlashcardDeck deck = flashcardDeckRepository.findById(deckId)
          .orElseThrow(() -> new FlashcardDeckNotFoundException());

    deck.setCardCount(deck.getCardCount() + 1);
    flashcardDeckRepository.save(deck);
  }

  @Override
  @Transactional
  public void updateStatus(Integer id, UpdateFlashcardDeckStatusRequest request) {
    log.info("(updateStatus) id: {}, request: {}", id, request);

    FlashcardDeck deck = flashcardDeckRepository.findById(id)
          .orElseThrow(() -> new FlashcardDeckNotFoundException());

    deck.setStatus(request.getStatus());
    flashcardDeckRepository.save(deck);
  }

  @Override
  public void checkName(CheckFlashcardDeckNameRequest request) {
    log.info("(checkName) request: {}", request);
    
    Integer currentUserId = getCurrentUserId();
    if (flashcardDeckRepository.existsByNameAndCreatedBy(request.getName(), currentUserId)) {
      throw new FlashcardDeckNameConflictException();
    }
  }

  @Override
  public FlashcardDeck getEntity(Integer id) {
    // ... existing code ...
    return null; // Placeholder return, actual implementation needed
  }

  private FlashcardDeckResponse convertToResponse(FlashcardDeck deck) {
    return FlashcardDeckResponse.builder()
          .id(deck.getId())
          .name(deck.getName())
          .description(deck.getDescription())
          .isSystem(deck.getIsSystem())
          .topicId(deck.getTopicId())
          .levelId(deck.getLevelId())
          .imageUrl(deck.getImageUrl())
          .cardCount(deck.getCardCount())
          .isPublic(deck.getIsPublic())
          .progressBarColor(deck.getProgressBarColor())
          .isActiveSelection(deck.getIsActiveSelection())
          .status(deck.getStatus())
          .build();
  }
}