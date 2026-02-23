package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.repository.topic.TopicRepository;
import com.olh.vocablearning.repository.vocabulary.VocabularyRepository;
import com.olh.vocablearning.service.GeminiAIService;
import com.olh.vocablearning.service.ai.AIRateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@RestController
@RequestMapping("/api/v1/test-ai")
@RequiredArgsConstructor
@Slf4j
public class TestAIController {
    
    private final GeminiAIService geminiAIService;
    private final VocabularyRepository vocabularyRepository;
    private final TopicRepository topicRepository;
    private final AIRateLimitService rateLimitService;
    
    @PostMapping("/prompt")
    public GeneralResponse<String> testPromptGeneration(@RequestBody AIGenerateExerciseRequest request) {
        log.info("Testing prompt generation with request: {}", request);
        
        try {
            // Lấy topic và vocabularies để tạo prompt
            Topic topic = topicRepository.findById(request.getTopicId())
                    .orElseThrow(() -> new RuntimeException("Topic not found"));
            
            List<Vocabulary> vocabularies = vocabularyRepository.findAllById(request.getVocabularyIds());
            
            // Tạo prompt (copy logic từ GeminiAIService.buildPrompt nhưng public)
            String prompt = buildTestPrompt(request, vocabularies, topic.getName());
            
            return GeneralResponse.ofSuccess(SUCCESS, prompt);
            
        } catch (Exception e) {
            log.error("Error testing prompt generation", e);
            throw new RuntimeException("Lỗi tạo prompt test: " + e.getMessage());
        }
    }
    
    @GetMapping("/topics")
    public GeneralResponse<List<Topic>> getAllTopics() {
        log.info("Getting all topics for testing");
        return GeneralResponse.ofSuccess(SUCCESS, topicRepository.findAll());
    }
    
    @GetMapping("/topics/{topicId}/vocabularies")
    public GeneralResponse<List<Vocabulary>> getVocabulariesByTopic(@PathVariable Integer topicId) {
        log.info("Getting vocabularies for topic: {}", topicId);
        
        // Sử dụng query để lấy vocabularies by topicId
        List<Vocabulary> vocabularies = vocabularyRepository.findAll().stream()
                .filter(v -> v.getTopicId() != null && v.getTopicId().equals(topicId))
                .filter(v -> v.getStatus() != Vocabulary.VocabularyStatus.DELETED)
                .toList();
        
        return GeneralResponse.ofSuccess(SUCCESS, vocabularies);
    }
    
    @PostMapping("/mock-ai")
    public GeneralResponse<Map<String, Object>> testMockAI(@RequestBody AIGenerateExerciseRequest request) {
        log.info("Testing with mock AI response");
        
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("request", request);
        mockResponse.put("status", "mock_success");
        mockResponse.put("message", "Đây là response giả lập để test logic");
        
        return GeneralResponse.ofSuccess(SUCCESS, mockResponse);
    }
    
    @PostMapping("/live-ai")
    public GeneralResponse<Object> testLiveAI(@RequestBody AIGenerateExerciseRequest request) {
        log.info("Testing with real Gemini AI");
        
        try {
            // Lấy topic và vocabularies
            Topic topic = topicRepository.findById(request.getTopicId())
                    .orElseThrow(() -> new RuntimeException("Topic not found"));
            
            List<Vocabulary> vocabularies = vocabularyRepository.findAllById(request.getVocabularyIds());
            
            // Gọi AI thực tế
            var questions = geminiAIService.generateQuestions(request, vocabularies, topic.getName());
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "live_success");
            response.put("questionsGenerated", questions.size());
            response.put("questions", questions);
            
            return GeneralResponse.ofSuccess(SUCCESS, response);
            
        } catch (Exception e) {
            log.error("Error testing live AI", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "live_error");
            errorResponse.put("error", e.getMessage());
            
            return GeneralResponse.ofSuccess(SUCCESS, errorResponse);
        }
    }
    
    @GetMapping("/rate-limit-status")
    public GeneralResponse<AIRateLimitService.RateLimitInfo> getRateLimitStatus() {
        log.info("Getting AI rate limit status");
        return GeneralResponse.ofSuccess(SUCCESS, rateLimitService.getCurrentLimits());
    }
    
    @PostMapping("/test-json-parsing")
    public GeneralResponse<Map<String, Object>> testJsonParsing(@RequestBody Map<String, String> request) {
        log.info("Testing JSON parsing from markdown");
        
        String testContent = request.get("content");
        if (testContent == null) {
            testContent = "```json\n{\"test\": \"value\", \"questions\": []}\n```";
        }
        
        Map<String, Object> result = new HashMap<>();
        try {
            // Simulate the extraction process
            String extracted = extractJsonFromMarkdownTest(testContent);
            result.put("original", testContent);
            result.put("extracted", extracted);
            result.put("status", "success");
            
            // Try to parse as JSON
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Object parsed = mapper.readValue(extracted, Object.class);
            result.put("parsed", parsed);
            
        } catch (Exception e) {
            result.put("original", testContent);
            result.put("status", "error");
            result.put("error", e.getMessage());
        }
        
        return GeneralResponse.ofSuccess(SUCCESS, result);
    }
    
    private String extractJsonFromMarkdownTest(String textContent) {
        if (textContent == null || textContent.trim().isEmpty()) {
            throw new RuntimeException("Text content trống");
        }
        
        String trimmed = textContent.trim();
        
        if (trimmed.startsWith("```json")) {
            int startIndex = trimmed.indexOf('\n', 7);
            if (startIndex == -1) {
                startIndex = 7;
            } else {
                startIndex++;
            }
            
            int endIndex = trimmed.lastIndexOf("```");
            if (endIndex == -1 || endIndex <= startIndex) {
                endIndex = trimmed.length();
            }
            
            return trimmed.substring(startIndex, endIndex).trim();
        }
        
        if (trimmed.startsWith("```")) {
            int startIndex = trimmed.indexOf('\n');
            if (startIndex == -1) {
                startIndex = 3;
            } else {
                startIndex++;
            }
            
            int endIndex = trimmed.lastIndexOf("```");
            if (endIndex == -1 || endIndex <= startIndex) {
                endIndex = trimmed.length();
            }
            
            return trimmed.substring(startIndex, endIndex).trim();
        }
        
        return trimmed;
    }
    
    private String buildTestPrompt(AIGenerateExerciseRequest request, List<Vocabulary> vocabularies, String topicName) {
        StringBuilder promptBuilder = new StringBuilder();
        
        // Template chính theo yêu cầu
        promptBuilder.append("Bạn là một giáo viên TOEIC giàu kinh nghiệm với nhiều năm giảng dạy, hiểu rõ cách thiết kế bài tập phù hợp với trình độ của người học. ");
        promptBuilder.append("Nhiệm vụ của bạn là tạo bài tập TOEIC phù hợp với trình độ của người học tiếng Anh, tập trung vào việc cải thiện kỹ năng TOEIC. ");
        promptBuilder.append("Người dùng là một học viên đang học tiếng Anh để nâng cao điểm số TOEIC. ");
        promptBuilder.append("Dựa trên thông tin đầu vào, hãy tạo bài tập hấp dẫn, có độ khó phù hợp, và đúng với định dạng TOEIC. ");
        promptBuilder.append("Bài tập chỉ bao gồm hai loại câu hỏi: trắc nghiệm 4 đáp án hoặc điền từ vào ô trống. ");
        promptBuilder.append("Đảm bảo bài tập có hướng dẫn rõ ràng, nội dung liên quan đến chủ đề được cung cấp, và kèm theo đáp án hoặc giải thích chi tiết.\n\n");
        
        // Thông tin đầu vào
        promptBuilder.append("Đầu vào (Input):\n");
        promptBuilder.append("Trình độ người học: ").append(request.getDifficulty().getDescription()).append("\n");
        promptBuilder.append("Phần thi TOEIC: Reading Part 5\n");
        promptBuilder.append("Loại câu hỏi: Trắc nghiệm 4 đáp án: ").append(request.getMultipleChoiceCount())
                     .append(" câu, điền từ vào ô trống: ").append(request.getFillInBlankCount()).append(" câu\n");
        promptBuilder.append("Chủ đề (Topic): ").append(topicName).append("\n");
        
        // Danh sách từ vựng
        promptBuilder.append("Danh sách từ vựng liên quan đến chủ đề: ");
        List<String> words = vocabularies.stream().map(Vocabulary::getWord).toList();
        promptBuilder.append(String.join(", ", words)).append("\n");
        
        promptBuilder.append("Số lượng câu hỏi: ").append(request.getTotalQuestions()).append("\n\n");
        
        // Yêu cầu format output
        promptBuilder.append("Đầu ra (Output): Trả về kết quả theo định dạng JSON CHÍNH XÁC sau:\n");
        promptBuilder.append("{\n");
        promptBuilder.append("  \"questions\": [\n");
        promptBuilder.append("    {\n");
        promptBuilder.append("      \"type\": \"MULTIPLE_CHOICE\" hoặc \"FILL_IN_THE_BLANK\",\n");
        promptBuilder.append("      \"content\": \"Nội dung câu hỏi\",\n");
        promptBuilder.append("      \"options\": [\"A\", \"B\", \"C\", \"D\"] (chỉ cho trắc nghiệm),\n");
        promptBuilder.append("      \"correctAnswer\": \"Đáp án đúng\",\n");
        promptBuilder.append("      \"explanation\": \"Giải thích chi tiết\"\n");
        promptBuilder.append("    }\n");
        promptBuilder.append("  ]\n");
        promptBuilder.append("}\n\n");
        
        promptBuilder.append("LƯU Ý QUAN TRỌNG:\n");
        promptBuilder.append("- CHỈ trả về JSON, không thêm text nào khác\n");
        promptBuilder.append("- Đối với câu trắc nghiệm: options phải có đúng 4 đáp án A, B, C, D\n");
        promptBuilder.append("- Đối với câu điền từ: không cần field options\n");
        promptBuilder.append("- correctAnswer phải chính xác và rõ ràng\n");
        promptBuilder.append("- Sử dụng từ vựng đã cho trong danh sách\n");
        promptBuilder.append("- Câu hỏi phải phù hợp với trình độ TOEIC đã chỉ định");
        
        return promptBuilder.toString();
    }
} 