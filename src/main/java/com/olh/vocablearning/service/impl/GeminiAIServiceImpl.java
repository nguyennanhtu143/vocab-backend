package com.olh.vocablearning.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.olh.vocablearning.dto.exercise.request.AIGenerateExerciseRequest;
import com.olh.vocablearning.dto.exercise.response.AIGeneratedQuestion;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.service.GeminiAIService;
import com.olh.vocablearning.service.ai.AIRateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class GeminiAIServiceImpl implements GeminiAIService {
    
    private final ObjectMapper objectMapper;
    private final AIRateLimitService rateLimitService;
    
    @Value("${app.gemini.api-key:}")
    private String geminiApiKey;
    
    @Value("${app.gemini.model:gemini-1.5-flash}")
    private String geminiModel;
    
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent";
    
    @Override
    public List<AIGeneratedQuestion> generateQuestions(AIGenerateExerciseRequest request, 
                                                       List<Vocabulary> vocabularies, 
                                                       String topicName) {
        try {
            // Kiểm tra rate limit trước khi gọi API
            rateLimitService.waitIfNeeded();
            
            String prompt = buildPrompt(request, vocabularies, topicName);
            log.info("Generated prompt for Gemini AI: {}", prompt.substring(0, Math.min(200, prompt.length())) + "...");
            
            String response = callGeminiAPI(prompt);
            log.info("Received response from Gemini AI");
            
            // Ghi nhận request sau khi thành công
            rateLimitService.recordRequest();
            
            return parseAIResponse(response);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Bị gián đoạn khi chờ rate limit", e);
        } catch (Exception e) {
            log.error("Error generating questions with Gemini AI", e);
            throw new RuntimeException("Không thể tạo bài tập bằng AI: " + e.getMessage(), e);
        }
    }
    
    private String buildPrompt(AIGenerateExerciseRequest request, List<Vocabulary> vocabularies, String topicName) {
        StringBuilder promptBuilder = new StringBuilder();
        
        // Template chính theo yêu cầu
        promptBuilder.append("Bạn là một giáo viên TOEIC giàu kinh nghiệm với nhiều năm giảng dạy, hiểu rõ cách thiết kế bài tập phù hợp với trình độ của người học. ");
        promptBuilder.append("Nhiệm vụ của bạn là tạo bài tập TOEIC phù hợp với trình độ của người học tiếng Anh, tập trung vào việc cải thiện kỹ năng TOEIC. ");
        promptBuilder.append("Người dùng là một học viên đang học tiếng Anh để nâng cao điểm số TOEIC. ");
        promptBuilder.append("Dựa trên thông tin đầu vào, hãy tạo bài tập hấp dẫn, có độ khó phù hợp, và đúng với định dạng TOEIC. ");
        promptBuilder.append("Bài tập bao gồm ba loại câu hỏi: trắc nghiệm 4 đáp án, điền từ vào ô trống, và sắp xếp từ thành câu. ");
        promptBuilder.append("Đảm bảo bài tập có hướng dẫn rõ ràng, nội dung liên quan đến chủ đề được cung cấp, và kèm theo đáp án hoặc giải thích chi tiết.\n\n");
        
        // Thông tin đầu vào
        promptBuilder.append("Đầu vào (Input):\n");
        promptBuilder.append("Trình độ người học: ").append(request.getDifficulty().getDescription()).append("\n");
        promptBuilder.append("Phần thi TOEIC: Reading Part 5\n");
        promptBuilder.append("Loại câu hỏi: Trắc nghiệm 4 đáp án: ").append(request.getMultipleChoiceCount())
                     .append(" câu, điền từ vào ô trống: ").append(request.getFillInBlankCount())
                     .append(" câu, sắp xếp từ thành câu: ").append(request.getWordOrderingCount()).append(" câu\n");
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
        promptBuilder.append("      \"type\": \"MULTIPLE_CHOICE\" hoặc \"FILL_IN_BLANK\" hoặc \"WORD_ORDERING\",\n");
        promptBuilder.append("      \"content\": \"Nội dung câu hỏi\",\n");
        promptBuilder.append("      \"options\": [\"A\", \"B\", \"C\", \"D\"] (chỉ cho trắc nghiệm),\n");
        promptBuilder.append("      \"words\": [\"word1\", \"word2\", \"word3\"] (chỉ cho sắp xếp từ),\n");
        promptBuilder.append("      \"correctAnswer\": \"Đáp án đúng\",\n");
        promptBuilder.append("      \"explanation\": \"Giải thích chi tiết\"\n");
        promptBuilder.append("    }\n");
        promptBuilder.append("  ]\n");
        promptBuilder.append("}\n\n");
        
        promptBuilder.append("LƯU Ý QUAN TRỌNG:\n");
        promptBuilder.append("- CHỈ trả về JSON, không thêm text nào khác\n");
        promptBuilder.append("- Đối với câu trắc nghiệm: options phải có đúng 4 đáp án A, B, C, D\n");
        promptBuilder.append("- Đối với câu điền từ: không cần field options và words\n");
        promptBuilder.append("- Đối với câu sắp xếp từ: cần field words (danh sách từ bị xáo trộn), không cần field options\n");
        promptBuilder.append("- correctAnswer phải chính xác và rõ ràng\n");
        promptBuilder.append("- Đối với sắp xếp từ: correctAnswer là câu hoàn chỉnh đã được sắp xếp đúng\n");
        promptBuilder.append("- Sử dụng từ vựng đã cho trong danh sách\n");
        promptBuilder.append("- Câu hỏi phải phù hợp với trình độ TOEIC đã chỉ định");
        
        return promptBuilder.toString();
    }
    
    private String callGeminiAPI(String prompt) {
        WebClient webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        
        Map<String, Object> requestBody = Map.of(
            "contents", List.of(Map.of(
                "parts", List.of(Map.of("text", prompt))
            )),
            "generationConfig", Map.of(
                "temperature", 0.7,
                "maxOutputTokens", 2048
            )
        );
        
        // Retry logic với exponential backoff
        int maxRetries = 3;
        int baseDelayMs = 1000; // 1 giây
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.info("Calling Gemini API, attempt {}/{}", attempt, maxRetries);
                
                Mono<String> response = webClient.post()
                        .uri(GEMINI_API_URL, geminiModel)
                        .header("x-goog-api-key", geminiApiKey)
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(String.class);
                
                return response.block();
                
            } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
                if (e.getStatusCode().value() == 429) {
                    // Rate limit exceeded
                    if (attempt < maxRetries) {
                        int delayMs = baseDelayMs * (int) Math.pow(2, attempt - 1); // Exponential backoff
                        log.warn("Gemini API rate limit exceeded (429). Retrying after {}ms... (attempt {}/{})", 
                                delayMs, attempt, maxRetries);
                        
                        try {
                            Thread.sleep(delayMs);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Bị gián đoạn khi chờ retry", ie);
                        }
                        continue; // Retry
                    } else {
                        throw new RuntimeException(
                            "Gemini API đã vượt quá giới hạn rate limit (429). " +
                            "Vui lòng đợi một lúc trước khi thử lại. " +
                            "Rate limit: 15 requests/minute cho free tier.", e);
                    }
                } else if (e.getStatusCode().value() == 403) {
                    throw new RuntimeException(
                        "API Key không hợp lệ hoặc hết quota. Vui lòng kiểm tra GEMINI_API_KEY.", e);
                } else {
                    throw new RuntimeException(
                        "Lỗi Gemini API: " + e.getStatusCode() + " - " + e.getMessage(), e);
                }
            } catch (Exception e) {
                if (attempt < maxRetries) {
                    log.warn("Lỗi kết nối Gemini API. Retrying... (attempt {}/{})", attempt, maxRetries, e);
                    try {
                        Thread.sleep(baseDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Bị gián đoạn khi chờ retry", ie);
                    }
                    continue;
                } else {
                    throw new RuntimeException("Lỗi kết nối đến Gemini API sau " + maxRetries + " lần thử: " + e.getMessage(), e);
                }
            }
        }
        
        throw new RuntimeException("Không thể kết nối đến Gemini API sau " + maxRetries + " lần thử");
    }
    
    private List<AIGeneratedQuestion> parseAIResponse(String response) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode candidatesNode = rootNode.get("candidates");
            
            if (candidatesNode == null || candidatesNode.isEmpty()) {
                throw new RuntimeException("Không nhận được kết quả từ Gemini AI");
            }
            
            JsonNode contentNode = candidatesNode.get(0).get("content").get("parts").get(0).get("text");
            String textContent = contentNode.asText();
            
            log.debug("Raw AI text content: {}", textContent);
            
            // Extract JSON từ markdown code block nếu có
            String jsonContent = extractJsonFromMarkdown(textContent);
            
            log.debug("Extracted JSON content: {}", jsonContent);
            
            // Parse JSON từ content đã extract
            JsonNode questionsRoot = objectMapper.readTree(jsonContent);
            JsonNode questionsArray = questionsRoot.get("questions");
            
            if (questionsArray == null || !questionsArray.isArray()) {
                throw new RuntimeException("Không tìm thấy mảng 'questions' trong response từ AI");
            }
            
            List<AIGeneratedQuestion> questions = new ArrayList<>();
            
            for (JsonNode questionNode : questionsArray) {
                AIGeneratedQuestion question = AIGeneratedQuestion.builder()
                        .type(AIGeneratedQuestion.QuestionType.valueOf(questionNode.get("type").asText()))
                        .content(questionNode.get("content").asText())
                        .correctAnswer(questionNode.get("correctAnswer").asText())
                        .explanation(questionNode.get("explanation") != null ? questionNode.get("explanation").asText() : null)
                        .build();
                
                // Set options cho trắc nghiệm
                if (question.getType() == AIGeneratedQuestion.QuestionType.MULTIPLE_CHOICE) {
                    JsonNode optionsNode = questionNode.get("options");
                    if (optionsNode != null && optionsNode.isArray()) {
                        List<String> options = new ArrayList<>();
                        for (JsonNode option : optionsNode) {
                            options.add(option.asText());
                        }
                        question.setOptions(options);
                    }
                }
                
                // Set words cho sắp xếp từ
                if (question.getType() == AIGeneratedQuestion.QuestionType.WORD_ORDERING) {
                    JsonNode wordsNode = questionNode.get("words");
                    if (wordsNode != null && wordsNode.isArray()) {
                        List<String> words = new ArrayList<>();
                        for (JsonNode word : wordsNode) {
                            words.add(word.asText());
                        }
                        question.setWords(words);
                    }
                }
                
                questions.add(question);
            }
            
            log.info("Successfully parsed {} questions from AI response", questions.size());
            
            return questions;
            
        } catch (Exception e) {
            log.error("Error parsing AI response: {}", response, e);
            throw new RuntimeException("Không thể phân tích kết quả từ AI: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extract JSON content từ markdown code block
     * Ví dụ: ```json\n{...}\n``` -> {...}
     */
    private String extractJsonFromMarkdown(String textContent) {
        if (textContent == null || textContent.trim().isEmpty()) {
            throw new RuntimeException("Text content từ AI trống");
        }
        
        String trimmed = textContent.trim();
        
        // Kiểm tra nếu bắt đầu với markdown code block
        if (trimmed.startsWith("```json")) {
            // Tìm vị trí bắt đầu và kết thúc của JSON
            int startIndex = trimmed.indexOf('\n', 7); // Tìm newline sau ```json
            if (startIndex == -1) {
                startIndex = 7; // Nếu không có newline, bắt đầu ngay sau ```json
            } else {
                startIndex++; // Bỏ qua newline
            }
            
            int endIndex = trimmed.lastIndexOf("```");
            if (endIndex == -1 || endIndex <= startIndex) {
                // Nếu không tìm thấy ``` cuối, lấy toàn bộ phần còn lại
                endIndex = trimmed.length();
            }
            
            String extracted = trimmed.substring(startIndex, endIndex).trim();
            log.debug("Extracted JSON from markdown: {} -> {}", trimmed.substring(0, Math.min(50, trimmed.length())), 
                     extracted.substring(0, Math.min(100, extracted.length())));
            return extracted;
        }
        
        // Nếu bắt đầu với ``` (không có json)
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
        
        // Nếu không có markdown wrapper, trả về nguyên bản
        return trimmed;
    }
} 