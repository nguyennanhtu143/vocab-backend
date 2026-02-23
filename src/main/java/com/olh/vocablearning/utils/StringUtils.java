package com.olh.vocablearning.utils;


import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Utility class for string operations
 */
public class StringUtils {

  private StringUtils() {
    // Private constructor to prevent instantiation
  }

  /**
   * Remove diacritics (accents) from a string
   *
   * @param text The input text with possible accents
   * @return String without accents, converted to lowercase
   */
  public static String removeAccent(String text) {
    if (text == null) {
      return "";
    }

    String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
    Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    return pattern.matcher(normalized).replaceAll("").toLowerCase();
  }
}
