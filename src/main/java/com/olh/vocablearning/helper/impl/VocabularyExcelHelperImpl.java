package com.olh.vocablearning.helper.impl;

import com.olh.vocablearning.dto.topic.TopicExcelData;
import com.olh.vocablearning.dto.vocabulary.VocabularyExcelData;
import com.olh.vocablearning.dto.wordtype.WordTypeCache;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.entity.vocabulary.VocabularyMeaning;
import com.olh.vocablearning.exception.ExcelProcessingException;
import com.olh.vocablearning.exception.InvalidExcelFormatException;
import com.olh.vocablearning.helper.VocabularyExcelHelper;
import com.olh.vocablearning.helper.base.impl.ExcelHelperImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class VocabularyExcelHelperImpl extends ExcelHelperImpl implements VocabularyExcelHelper {
  private static final Pattern TOPIC_PATTERN = Pattern.compile(".*Từ vựng về\\s+(.+)");
  private static final String EXCEL_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";


  @Override
  public List<TopicExcelData> parseExcelFile(MultipartFile file, Map<String, WordTypeCache> wordTypeMap) {
    if (!isExcelFormat(file)) {
      throw new InvalidExcelFormatException("Invalid Excel file format");
    }

    List<TopicExcelData> topicDataList = new ArrayList<>();

    try (InputStream is = file.getInputStream();
         Workbook workbook = new XSSFWorkbook(is)) {

      int numberOfSheets = workbook.getNumberOfSheets();

      for (int i = 0; i < numberOfSheets; i++) {
        Sheet sheet = workbook.getSheetAt(i);

        if (sheet.getPhysicalNumberOfRows() < 2) {
          continue;
        }

        TopicExcelData topicData = processSheet(sheet, wordTypeMap);
        if (topicData != null) {
          topicDataList.add(topicData);
        }
      }

      return topicDataList;

    } catch (IOException e) {
      log.error("Failed to parse Excel file", e);
      throw new ExcelProcessingException("Failed to process Excel file: " + e.getMessage());
    }
  }

  @Override
  public String extractTopicName(String topicCell) {
    if (topicCell == null || topicCell.isEmpty()) {
      throw new InvalidExcelFormatException("Topic cell is empty");
    }

    Matcher matcher = TOPIC_PATTERN.matcher(topicCell);
    if (matcher.find()) {
      return matcher.group(1).trim();
    }

    throw new InvalidExcelFormatException("Invalid topic format. Expected pattern 'Từ vựng về <topic name>'");
  }


  private TopicExcelData processSheet(Sheet sheet, Map<String, WordTypeCache> wordTypeMap) {
    try {
      Row headerRow = sheet.getRow(0);
      if (headerRow == null) {
        return null;
      }

      Cell topicCell = headerRow.getCell(0);
      if (topicCell == null) {
        return null;
      }

      String topicCellValue = topicCell.getStringCellValue();
      String topicName = extractTopicName(topicCellValue);

      Topic topic = new Topic();
      topic.setName(topicName);
      topic.setIsActive(true);
      topic.setOrderIndex(0);

      TopicExcelData topicData = new TopicExcelData();
      topicData.setTopic(topic);

      Row columnHeaderRow = sheet.getRow(1);

      if (columnHeaderRow == null) {
        return topicData;
      }

      for (int rowIndex = 2; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) continue;

        VocabularyExcelData vocabularyData = processVocabularyRow(row, wordTypeMap);
        if (vocabularyData != null) {
          topicData.getVocabularies().add(vocabularyData);
        }
      }

      return topicData;
    } catch (Exception e) {
      log.error("Error processing sheet", e);
      throw new ExcelProcessingException("Error processing Excel sheet: " + e.getMessage());
    }
  }

  private VocabularyExcelData processVocabularyRow(Row row, Map<String, WordTypeCache> wordTypeMap) {
    if (isEmptyRow(row)) {
      return null;
    }

    try {
      String word = getCellStringValue(row, 0);
      if (word == null || word.trim().isEmpty()) {
        return null;
      }

      String pronunciation = getCellStringValue(row, 2);
      String wordType = getCellStringValue(row, 1);
      String meaningEng = getCellStringValue(row, 3);
      String meaningViet = getCellStringValue(row, 3);

      Vocabulary vocabulary = new Vocabulary();
      vocabulary.setWord(word);
      vocabulary.setPronunciation(pronunciation);
      vocabulary.setStatus(Vocabulary.VocabularyStatus.ACTIVE);

      VocabularyExcelData vocabData = new VocabularyExcelData();
      vocabData.setVocabulary(vocabulary);

      if (wordType != null && !wordType.trim().isEmpty() &&
            meaningViet != null && !meaningViet.trim().isEmpty()) {

        WordTypeCache wordTypeObj = wordTypeMap.get(wordType.trim().toLowerCase());
        if (wordTypeObj != null) {
          VocabularyMeaning meaning = new VocabularyMeaning();
          meaning.setWordTypeId(wordTypeObj.getId());
          meaning.setMeaningEnglish(meaningEng);
          meaning.setMeaningVietnamese(meaningViet);

          vocabData.getMeanings().add(meaning);
        }
      }

      return vocabData;
    } catch (Exception e) {
      log.error("Error processing vocabulary row", e);
      return null;
    }
  }

  private boolean isEmptyRow(Row row) {
    if (row == null) {
      return true;
    }

    boolean isEmpty = true;
    for (int i = 0; i < 5; i++) {
      if (row.getCell(i) != null && row.getCell(i).getCellType() != CellType.BLANK) {
        isEmpty = false;
        break;
      }
    }

    return isEmpty;
  }

  private String getCellStringValue(Row row, int cellIndex) {
    Cell cell = row.getCell(cellIndex);
    if (cell == null) {
      return null;
    }

    switch (cell.getCellType()) {
      case STRING:
        return cell.getStringCellValue();
      case NUMERIC:
        return String.valueOf(cell.getNumericCellValue());
      case BOOLEAN:
        return String.valueOf(cell.getBooleanCellValue());
      case FORMULA:
        FormulaEvaluator evaluator = row.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator();
        CellValue cellValue = evaluator.evaluate(cell);
        return switch (cellValue.getCellType()) {
          case STRING -> cellValue.getStringValue();
          case NUMERIC -> String.valueOf(cellValue.getNumberValue());
          case BOOLEAN -> String.valueOf(cellValue.getBooleanValue());
          default -> null;
        };
      default:
        return null;
    }
  }

  public static void main(String[] args) {
    String filePath = "C:\\Users\\khiemkn\\Downloads\\3000 Từ vựng tiếng Anh thông dụng oxford theo chủ đề.xlsx";

    Set<String> uniquePartsOfSpeech = new HashSet<>();

    try (FileInputStream fis = new FileInputStream(new File(filePath));
         Workbook workbook = new XSSFWorkbook(fis)) {

      for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
        Sheet sheet = workbook.getSheetAt(sheetIndex);
        System.out.println("Đang đọc sheet: " + sheet.getSheetName());

        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
          Row row = sheet.getRow(rowIndex);
          if (row != null) {
            Cell cell = row.getCell(1); // Cột B

            if (cell != null) {
              String partOfSpeech = cell.getStringCellValue().trim();
              if (!partOfSpeech.isEmpty()) {
                uniquePartsOfSpeech.add(partOfSpeech);
              }
            }
          }
        }
      }

      System.out.println("\nDanh sách các từ loại duy nhất từ tất cả các sheet:");
      for (String pos : uniquePartsOfSpeech) {
        System.out.println(pos);
      }

    } catch (IOException e) {
      System.err.println("Lỗi khi đọc file Excel: " + e.getMessage());
    }
  }

}
