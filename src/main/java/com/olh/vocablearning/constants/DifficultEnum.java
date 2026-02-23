package com.olh.vocablearning.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.olh.vocablearning.utils.EnumUtils;
import jakarta.persistence.AttributeConverter;
import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@Getter
public enum DifficultEnum implements PersistableEnum<Integer>{
  EASY(1, "active"),
  MEDIUM(2, "inactive"),
  HARD(3, "deleted");

  private final Integer value;
  private final String name;

  @JsonCreator
  public static DifficultEnum fromStrValue(String strValue) {
    return Arrays.stream(values())
        .filter(
            shopVolumeStatus -> {
              try {
                return shopVolumeStatus.name().equals(strValue)
                    || (NumberUtils.isCreatable(strValue)
                    && shopVolumeStatus.getValue().equals(Integer.valueOf(strValue)));
              } catch (Exception e) {
                return false;
              }
            })
        .findFirst()
        .orElse(null);
  }

  @Component
  public static class ShopVolumeStatusConverter implements
      org.springframework.core.convert.converter.Converter<String, DifficultEnum> {
    @Override
    public DifficultEnum convert(String strValue) {
      return Arrays.stream(values())
          .filter(
              shopVolumeStatus -> {
                try {
                  return shopVolumeStatus.name().equals(strValue)
                      || (NumberUtils.isCreatable(strValue)
                      && shopVolumeStatus.getValue().equals(Integer.valueOf(strValue)));
                } catch (Exception e) {
                  return false;
                }
              })
          .findFirst()
          .orElse(null);
    }
  }
  public static final class Converter implements
      AttributeConverter<DifficultEnum, Integer> {

    @Override
    public Integer convertToDatabaseColumn(DifficultEnum attribute) {
      return attribute.getValue();
    }

    @Override
    public DifficultEnum convertToEntityAttribute(Integer dbData) {
      return EnumUtils.getEnumFromValue(DifficultEnum.class, dbData);
    }
  }
}
