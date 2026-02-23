package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.vocabulary.VocabularyUserNote;
import com.olh.vocablearning.exception.VocabularyUserNoteNotFoundException;
import com.olh.vocablearning.repository.vocabulary.VocabularyUserNoteRepository;
import com.olh.vocablearning.service.VocabularyUserNoteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VocabularyUserNoteServiceImpl implements VocabularyUserNoteService {

  private final VocabularyUserNoteRepository vocabularyUserNoteRepository;

  @Override
  public boolean noteExistsForVocabulary(Integer userId, Integer vocabularyId) {
    log.info("(noteExistsForVocabulary) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return vocabularyUserNoteRepository.existsByUserIdAndVocabularyId(userId, vocabularyId);
  }

  @Override
  public Optional<VocabularyUserNote> findByUserIdAndVocabularyId(Integer userId, Integer vocabularyId) {
    log.info("(findByUserIdAndVocabularyId) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return vocabularyUserNoteRepository.findByUserIdAndVocabularyId(userId, vocabularyId);
  }

  @Override
  public VocabularyUserNote findByUserIdAndVocabularyIdOrThrow(Integer userId, Integer vocabularyId) {
    log.info("(findByUserIdAndVocabularyIdOrThrow) userId: {}, vocabularyId: {}", userId, vocabularyId);
    return findByUserIdAndVocabularyId(userId, vocabularyId)
          .orElseThrow(() -> {
            log.error("(findByUserIdAndVocabularyIdOrThrow) not found note - userId: {}, vocabularyId: {}",
                  userId, vocabularyId);
            return new VocabularyUserNoteNotFoundException();
          });
  }

  @Override
  public List<VocabularyUserNote> findNotesByUserIdAndVocabularyIds(Integer userId, List<Integer> vocabularyIds) {
    log.info("(findNotesByUserIdAndVocabularyIds) userId: {}, vocabularyIds.size: {}", userId, vocabularyIds.size());
    return vocabularyUserNoteRepository.findByUserIdAndVocabularyIdIn(userId, vocabularyIds);
  }

  @Override
  @Transactional
  public VocabularyUserNote createNote(Integer userId, Integer vocabularyId, String noteContent) {
    log.info("(createNote) userId: {}, vocabularyId: {}, noteLength: {}",
          userId, vocabularyId, noteContent != null ? noteContent.length() : 0);

    if (noteExistsForVocabulary(userId, vocabularyId)) {
      log.warn("(createNote) Ghi chú đã tồn tại, không thể tạo mới - userId: {}, vocabularyId: {}", userId, vocabularyId);
      return updateNote(userId, vocabularyId, noteContent);
    }

    VocabularyUserNote note = new VocabularyUserNote();
    note.setUserId(userId);
    note.setVocabularyId(vocabularyId);
    note.setNote(noteContent);
    log.info("(createNote) Lưu ghi chú mới - userId: {}, vocabularyId: {}", userId, vocabularyId);
    return vocabularyUserNoteRepository.save(note);
  }

  @Override
  @Transactional
  public VocabularyUserNote updateNote(Integer userId, Integer vocabularyId, String noteContent) {
    log.info("(updateNote) userId: {}, vocabularyId: {}, noteLength: {}",
          userId, vocabularyId, noteContent != null ? noteContent.length() : 0);

    VocabularyUserNote existingNote = findByUserIdAndVocabularyIdOrThrow(userId, vocabularyId);

    // Kiểm tra nội dung ghi chú có thay đổi không để tránh cập nhật không cần thiết
    if (Objects.requireNonNull(noteContent).equals(existingNote.getNote())) {
      log.info("(updateNote) Bỏ qua cập nhật do nội dung không thay đổi - userId: {}, vocabularyId: {}",
            userId, vocabularyId);
      return existingNote;
    }

    existingNote.setNote(noteContent);
    log.info("(updateNote) Cập nhật ghi chú - userId: {}, vocabularyId: {}", userId, vocabularyId);
    return vocabularyUserNoteRepository.save(existingNote);
  }

  @Override
  @Transactional
  public VocabularyUserNote saveOrUpdateNote(Integer userId, Integer vocabularyId, String noteContent) {
    log.info("(saveOrUpdateNote) userId: {}, vocabularyId: {}, noteLength: {}",
          userId, vocabularyId, noteContent != null ? noteContent.length() : 0);

    if (noteExistsForVocabulary(userId, vocabularyId)) {
      return updateNote(userId, vocabularyId, noteContent);
    } else {
      return createNote(userId, vocabularyId, noteContent);
    }
  }

  @Override
  public String getUserNoteForVocabulary(Integer userId, Integer vocabularyId) {
    return vocabularyUserNoteRepository.findByUserIdAndVocabularyId(userId, vocabularyId)
          .map(VocabularyUserNote::getNote)
          .orElse(null);
  }

}
