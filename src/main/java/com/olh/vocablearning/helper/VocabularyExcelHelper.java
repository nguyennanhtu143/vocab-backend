package com.olh.vocablearning.helper;

import com.olh.vocablearning.dto.topic.TopicExcelData;
import com.olh.vocablearning.dto.wordtype.WordTypeCache;
import com.olh.vocablearning.helper.base.ExcelHelper;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface VocabularyExcelHelper extends ExcelHelper {
  List<TopicExcelData> parseExcelFile(MultipartFile file, Map<String, WordTypeCache> wordTypeMap);

  String extractTopicName(String topicCell);
}
