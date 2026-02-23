package com.olh.vocablearning.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class VocabularyConstants {
  public static final String SUCCESS = "success";

  public static final String SORT_ASC = "a_z";
  public static final String SORT_DESC = "z_a";
  public static final String SORT_LATEST = "latest";
  public static final String DEFAULT_SORT = SORT_ASC;

  public static final String SORT_ASC_AND_DESC_FIELD = "word";
  public static final String SORT_LATEST_AND_DESC_FIELD = "createdAt";

  public static class AuditorConstant {
    private AuditorConstant() {
    }

    public static final String ANONYMOUS = "anonymousUser";
    public static final String SYSTEM = "SYSTEM";
    public static final String UN_ASSIGNED = "Chưa có";
    public static final String BEARER_TOKEN_TYPE_START = "Bearer ";

    public static String[] MATCHER_USER_API = {"/api/v1/auth/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"
          , "/actuator/", "/api/v1/reports/**", "/api/v1/topics", "/api/v1/levels", "/api/v1/vocabularies/filter", "/api/v1/vocabularies/{id}" ,
          "/api/v1/flashcard-decks/public", "/api/v1/flashcards/decks/{id}"};

  }
}