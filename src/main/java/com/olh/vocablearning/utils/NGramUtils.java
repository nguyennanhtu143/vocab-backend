package com.olh.vocablearning.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class NGramUtils {
  public static String generateNgram(String word) {
    if (word == null || word.isEmpty()) {
      return "";
    }

    StringBuilder ngram = new StringBuilder();
    word = word.toLowerCase();

    // 2-gram
    for (int i = 0; i < word.length() - 1; i++) {
      if (i > 0) ngram.append(" ");
      ngram.append(word, i, i + 2);
    }

    // 3-gram
    if (word.length() >= 3) {
      for (int i = 0; i < word.length() - 2; i++) {
        ngram.append(" ").append(word, i, i + 3);
      }
    }

    return ngram.toString();
  }

}
