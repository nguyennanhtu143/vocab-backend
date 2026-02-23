package com.olh.vocablearning.repository.custom.impl;

import com.olh.vocablearning.dto.level.LevelDTO;
import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import com.olh.vocablearning.dto.topic.TopicDTO;
import com.olh.vocablearning.repository.custom.VocabularyCustomRepository;
import com.olh.vocablearning.utils.VocabularySearchUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.olh.vocablearning.constants.CommonConstants.DEFAULT_USER_ID;
import static com.olh.vocablearning.utils.NGramUtils.generateNgram;

@Repository
@RequiredArgsConstructor
@Slf4j
public class VocabularyCustomRepositoryImpl implements VocabularyCustomRepository {
  @PersistenceContext
  private final EntityManager entityManager;

  @Override
  public Page<VocabularyResponse> filter(VocabularyFilterRequest request, Pageable pageable) {
    Map<String, Object> params = new HashMap<>();
    StringBuilder queryBuilder = new StringBuilder();
    StringBuilder countQueryBuilder = new StringBuilder();
    StringBuilder whereClauseBuilder = new StringBuilder();

    queryBuilder.append("""
          SELECT DISTINCT
               v.id,
               v.word,
               v.pronunciation,
               v.topic_id,
               t.name AS topicName,
               v.level_id,
               l.name AS levelName,
               v.image_url AS imageUrl,
               v.audio_url,
               CASE WHEN fv.id IS NOT NULL THEN true ELSE false END AS isFavorite,
               v.created_at
          """);

    if (Boolean.TRUE.equals(request.getNgramMatch()) && StringUtils.hasText(request.getKeyword())) {
      queryBuilder.append(", MATCH(v.word_ngram) AGAINST(:keywordNgram IN BOOLEAN MODE) AS relevance ");
    }

    queryBuilder.append("""
           FROM vocabularies v
           LEFT JOIN topics t ON v.topic_id = t.id
           LEFT JOIN levels l ON v.level_id = l.id
           LEFT JOIN favorite_vocabularies fv ON v.id = fv.vocabulary_id AND fv.user_id = :userId
           LEFT JOIN vocabulary_meanings vm ON v.id = vm.vocabulary_id
          """);

    countQueryBuilder.append("""
              SELECT COUNT(DISTINCT v.id)
              FROM vocabularies v
              LEFT JOIN topics t ON v.topic_id = t.id
              LEFT JOIN levels l ON v.level_id = l.id
              LEFT JOIN favorite_vocabularies fv ON v.id = fv.vocabulary_id AND fv.user_id = :userId
              LEFT JOIN vocabulary_meanings vm ON v.id = vm.vocabulary_id
          """);

    params.put("userId", request.getUserId() != null ? request.getUserId() : DEFAULT_USER_ID);

    whereClauseBuilder.append(" WHERE v.status = 'ACTIVE' ");

    if (StringUtils.hasText(request.getKeyword())) {
      String keyword = request.getKeyword();
      if (Boolean.TRUE.equals(request.getExactMatch())) {
        whereClauseBuilder.append(" AND (v.word = :exactKeyword OR vm.meaning_vietnamese LIKE '%' :exactKeyword '%') ");
        params.put("exactKeyword", keyword);
      } else if (Boolean.TRUE.equals(request.getPrefixMatch())) {
        whereClauseBuilder.append(" AND (v.word LIKE :prefixKeyword OR vm.meaning_vietnamese LIKE :prefixKeyword) ");
        params.put("prefixKeyword", keyword + "%");
      } else if (Boolean.TRUE.equals(request.getNgramMatch())) {
        String keywordNgram = generateNgram(keyword);
        params.put("keywordNgram", keywordNgram);
        double scoreThreshold = VocabularySearchUtils.calculateScoreThreshold(keyword);
        whereClauseBuilder.append(" AND MATCH(v.word_ngram) AGAINST(:keywordNgram IN NATURAL LANGUAGE MODE) > ").append(scoreThreshold).append(" ");
        int maxAllowedDistance = VocabularySearchUtils.calculateMaxAllowedDistance(keyword);
        whereClauseBuilder.append(" AND (CHAR_LENGTH(v.word) BETWEEN :minLength AND :maxLength) ");
        params.put("minLength", Math.max(1, keyword.length() - maxAllowedDistance));
        params.put("maxLength", keyword.length() + maxAllowedDistance);
      } else {
        whereClauseBuilder.append(" AND vm.meaning_vietnamese LIKE :keywordLike ");
        params.put("keywordLike", "%" + keyword + "%");
      }
    }

    if (request.getTopicIds() != null && !request.getTopicIds().isEmpty()) {
      whereClauseBuilder.append(" AND v.topic_id IN :topicIds ");
      params.put("topicIds", request.getTopicIds());
    }

    if (request.getLevelIds() != null && !request.getLevelIds().isEmpty()) {
      whereClauseBuilder.append(" AND v.level_id IN :levelIds ");
      params.put("levelIds", request.getLevelIds());
    }

    if (request.getFavoritesOnly() != null && request.getFavoritesOnly()) {
      whereClauseBuilder.append(" AND fv.id IS NOT NULL ");
    }

    queryBuilder.append(whereClauseBuilder);
    countQueryBuilder.append(whereClauseBuilder);

    if (Boolean.TRUE.equals(request.getNgramMatch()) && StringUtils.hasText(request.getKeyword())) {
      queryBuilder.append(" ORDER BY relevance DESC, v.word ASC ");
    } else if (pageable.getSort().isSorted()) {
      String sortField = pageable.getSort().iterator().next().getProperty();
      String direction = pageable.getSort().iterator().next().getDirection().toString();

      queryBuilder.append(" ORDER BY ");

      if (sortField.equals("createdAt")) {
        queryBuilder.append("v.created_at ");
      } else {
        queryBuilder.append("v.word ");
      }

      queryBuilder.append(direction);
    } else {
      queryBuilder.append(" ORDER BY v.word ASC ");
    }

    Query query = entityManager.createNativeQuery(queryBuilder.toString());
    Query countQuery = entityManager.createNativeQuery(countQueryBuilder.toString());

    params.forEach((key, value) -> {
      query.setParameter(key, value);
      countQuery.setParameter(key, value);
    });

    query.setFirstResult((int) pageable.getOffset());
    query.setMaxResults(pageable.getPageSize());

    long total = ((Number) countQuery.getSingleResult()).longValue();
    if (total == 0) {
      return new PageImpl<>(new ArrayList<>(), pageable, total);
    }

    @SuppressWarnings("unchecked")
    List<Object[]> results = query.getResultList();
    List<VocabularyResponse> vocabularies = convertToVocabularyDTOs(results);

    return new PageImpl<>(vocabularies, pageable, total);
  }

  private List<VocabularyResponse> convertToVocabularyDTOs(List<Object[]> results) {
    List<VocabularyResponse> vocabularies = new ArrayList<>();

    for (Object[] result : results) {
      VocabularyResponse dto = new VocabularyResponse();

      int i = 0;
      dto.setId(result[i++] != null ? ((Number) result[i - 1]).intValue() : null);
      dto.setWord((String) result[i++]);
      dto.setPronunciation((String) result[i++]);

      if (result[i] != null) {
        dto.setTopic(TopicDTO.of((Integer) result[i++], (String) result[i++]));
      } else {
        dto.setTopic(null);
        i += 2;
      }

      if (result[i] != null) {
        dto.setLevel(LevelDTO.of((Integer) result[i++], (String) result[i++]));
      } else {
        dto.setLevel(null);
        i += 2;
      }

      dto.setImageUrl(result[i++] != null ? (String) result[i - 1] : null);
      dto.setAudioUrl(result[i++] != null ? (String) result[i - 1] : null);

      Object isFavoriteResult = result[i];
      if (isFavoriteResult != null) {
        switch (isFavoriteResult) {
          case Boolean booleanValue -> dto.setIsFavorite(booleanValue);
          case Number numberValue -> dto.setIsFavorite(numberValue.intValue() == 1);
          default -> dto.setIsFavorite(false);
        }
      } else {
        dto.setIsFavorite(false);
      }

      vocabularies.add(dto);
    }

    return vocabularies;
  }
}