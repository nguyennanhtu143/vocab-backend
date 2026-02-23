package com.olh.vocablearning.helper.base.impl;

import com.olh.vocablearning.helper.base.ExcelHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ExcelHelperImpl implements ExcelHelper {
  private static final String EXCEL_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
  private static final String EXCEL_TYPE_OLD = "application/vnd.ms-excel";

  @Override
  public boolean isExcelFormat(MultipartFile file) {
    return file != null && (
          EXCEL_TYPE.equals(file.getContentType()) ||
                EXCEL_TYPE_OLD.equals(file.getContentType()) ||
                (file.getOriginalFilename() != null && (
                      file.getOriginalFilename().endsWith(".xlsx") ||
                            file.getOriginalFilename().endsWith(".xls")
                ))
    );
  }

  @Override
  public String getCellStringValue(Cell cell) {
    if (cell == null) {
      return "";
    }

    switch (cell.getCellType()) {
      case STRING:
        return cell.getStringCellValue();

      case NUMERIC:
        if (DateUtil.isCellDateFormatted(cell)) {
          return cell.getLocalDateTimeCellValue().toString();
        } else {
          // Convert to string but remove trailing .0 if it's a whole number
          double value = cell.getNumericCellValue();
          if (value == Math.floor(value)) {
            return String.format("%.0f", value);
          } else {
            return String.valueOf(value);
          }
        }

      case BOOLEAN:
        return String.valueOf(cell.getBooleanCellValue());

      case FORMULA:
        try {
          return String.valueOf(cell.getStringCellValue());
        } catch (Exception e) {
          try {
            return String.valueOf(cell.getNumericCellValue());
          } catch (Exception ex) {
            return "";
          }
        }

      default:
        return "";
    }
  }

  @Override
  public boolean isRowEmpty(Row row, int minColumns) {
    if (row == null) {
      return true;
    }

    for (int i = 0; i < minColumns; i++) {
      Cell cell = row.getCell(i);
      if (cell != null && cell.getCellType() != CellType.BLANK) {
        String value = getCellStringValue(cell).trim();
        if (!value.isEmpty()) {
          return false;
        }
      }
    }

    return true;
  }
}
