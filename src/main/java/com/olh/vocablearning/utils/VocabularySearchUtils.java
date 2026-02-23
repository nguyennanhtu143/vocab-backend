package com.olh.vocablearning.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class VocabularySearchUtils {
  public static int calculateMaxAllowedDistance(String keyword) {
    if (keyword == null || keyword.isEmpty()) {
      throw new IllegalArgumentException("Keyword cannot be null or empty");
    }
    return keyword.length() <= 4 ? 2 : 3;
  }

  public static double calculateScoreThreshold(String keyword) {
    if (keyword == null || keyword.isEmpty()) {
      throw new IllegalArgumentException("Keyword cannot be null or empty");
    }
    return 1.0 + (keyword.length() / 10.0);
  }
}
