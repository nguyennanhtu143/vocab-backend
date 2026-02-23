package com.olh.vocablearning.helper.base;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.web.multipart.MultipartFile;

public interface ExcelHelper {
  boolean isExcelFormat(MultipartFile file);

  String getCellStringValue(Cell cell);

  boolean isRowEmpty(Row row, int minColumns);
}
