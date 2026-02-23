package com.olh.vocablearning.dto.common;


import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.utils.DateUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor(staticName = "of")
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class GeneralResponse<T> {
  private int status;
  private String message;
  private T data;
  private String timestamp;

  public static <T> GeneralResponse<T> of(int status, String message, T data) {
    return of(status, message, data, DateUtils.getCurrentDateString());
  }

  public static <T> GeneralResponse<T> of(int status, String message) {
    return of(status, message, null, DateUtils.getCurrentDateString());
  }

  public static <T> GeneralResponse<T> ofSuccess(String message, T data) {
    return of(HttpStatus.OK.value(), message, data, DateUtils.getCurrentDateString());
  }

  public static <T> GeneralResponse<T> ofSuccess(String message) {
    return of(HttpStatus.OK.value(), message, null, DateUtils.getCurrentDateString());
  }

  public static <T> GeneralResponse<T> ofCreated(String message, T data) {
    return of(HttpStatus.CREATED.value(), message, data, DateUtils.getCurrentDateString());
  }
}
