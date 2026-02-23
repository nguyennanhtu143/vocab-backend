package com.olh.vocablearning.utils;

import com.olh.vocablearning.constants.PersistableEnum;
import java.util.Arrays;
import java.util.Objects;
import lombok.Generated;



public final class EnumUtils {
  public static <T extends Enum<T> & PersistableEnum<V>, V> T getEnumFromValue(Class<T> enumClass, V value) {
    T[] enumConstants = enumClass.getEnumConstants();
    return Objects.isNull(enumConstants) ? null : Arrays.stream(enumConstants).filter((constant) -> {
      return ((PersistableEnum)constant).getValue().equals(value);
    }).findFirst().orElse(null);
  }

  public static <T extends Enum<T> & PersistableEnum<V>, V> T getEnumFromName(Class<T> enumClass, String value) {
    T[] enumConstants = enumClass.getEnumConstants();
    return Objects.isNull(enumConstants) ? null : Arrays.stream(enumConstants).filter((constant) -> {
      return constant.toString().equals(value);
    }).findFirst().orElse(null);
  }

  @Generated
  private EnumUtils() {
  }
}