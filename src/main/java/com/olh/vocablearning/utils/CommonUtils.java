package com.olh.vocablearning.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CommonUtils {
  public static boolean isNullOrEmpty(Object input) {
    if (input instanceof String) {
      return ((String) input).trim().isEmpty();
    }

    if (input instanceof List) {
      return ((List<?>) input).isEmpty();
    }

    return input == null;
  }
}
