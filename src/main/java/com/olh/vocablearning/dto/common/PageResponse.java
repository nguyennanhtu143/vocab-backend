package com.olh.vocablearning.dto.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor(staticName = "of")
@NoArgsConstructor
public class PageResponse<T> {
  private List<T> data;
  private int total;
  private int page;
  private int size;
  private int totalPage;

  public static <T> PageResponse<T> of(List<T> data, int total) {
    return of(data, total, 1, 0, 0);
  }
}
