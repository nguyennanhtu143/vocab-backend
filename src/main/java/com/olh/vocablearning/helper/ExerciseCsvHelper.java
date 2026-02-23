package com.olh.vocablearning.helper;

import com.olh.vocablearning.dto.exercise.request.CreateExerciseRequest;
import com.olh.vocablearning.dto.exercise.request.CreateQuestionRequest;
import com.olh.vocablearning.dto.exercise.request.CreateAnswerRequest;
import com.olh.vocablearning.entity.exercise.Exercise;
import com.olh.vocablearning.entity.exercise.Question;
import com.olh.vocablearning.entity.exercise.Answer;
import com.olh.vocablearning.exception.InvalidCsvFormatException;
import com.olh.vocablearning.service.QuestionService;
import com.olh.vocablearning.service.AnswerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ExerciseCsvHelper {
    private static final String[] HEADERS = {
        "exercise_key", "exercise_title", "exercise_description", "topic_id", "level_id", 
        "exercise_type_id", "time_limit", "total_questions", "passing_score", "is_active",
        "question_key", "question_text", "question_type", "difficulty", "explanation", 
        "order_index", "answer_text", "is_correct", "order_index_answer"
    };

    private static QuestionService questionService;
    private static AnswerService answerService;

    public static void setServices(QuestionService questionService, AnswerService answerService) {
        ExerciseCsvHelper.questionService = questionService;
        ExerciseCsvHelper.answerService = answerService;
    }

    public static List<CreateExerciseRequest> parseCsvFile(MultipartFile file) {
        log.info("start parsing csv file");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                     .setHeader(HEADERS)
                     .setSkipHeaderRecord(true)
                     .build())) {

            Map<String, CreateExerciseRequest> exerciseMap = new HashMap<>();
            Map<String, Map<String, CreateQuestionRequest>> questionMap = new HashMap<>();

            for (CSVRecord record : csvParser) {
                String exerciseKey = record.get("exercise_key");
                String questionKey = record.get("question_key");

                // Create or get exercise
                CreateExerciseRequest exerciseRequest = exerciseMap.computeIfAbsent(exerciseKey, k -> {
                    CreateExerciseRequest request = new CreateExerciseRequest();
                    request.setTitle(record.get("exercise_title"));
                    request.setDescription(record.get("exercise_description"));
                    request.setTopicId(Integer.parseInt(record.get("topic_id")));
                    request.setLevelId(Integer.parseInt(record.get("level_id")));
                    request.setExerciseTypeId(Integer.parseInt(record.get("exercise_type_id")));
                    request.setTimeLimit(Integer.parseInt(record.get("time_limit")));
                    request.setTotalQuestions(Integer.parseInt(record.get("total_questions")));
                    request.setPassingScore(Integer.parseInt(record.get("passing_score")));
                    request.setIsActive(Boolean.parseBoolean(record.get("is_active")));
                    request.setQuestions(new ArrayList<>());
                    return request;
                });

                // Create or get question map for this exercise
                Map<String, CreateQuestionRequest> exerciseQuestions = questionMap.computeIfAbsent(exerciseKey, k -> new HashMap<>());

                // Create or get question
                CreateQuestionRequest questionRequest = exerciseQuestions.computeIfAbsent(questionKey, k -> {
                    CreateQuestionRequest request = new CreateQuestionRequest();
                    request.setQuestionText(record.get("question_text"));
                    request.setQuestionType(record.get("question_type"));
                    request.setDifficulty(record.get("difficulty"));
                    request.setExplanation(record.get("explanation"));
                    request.setOrderIndex(Integer.parseInt(record.get("order_index")));
                    request.setAnswers(new ArrayList<>());
                    return request;
                });

                // Create answer
                CreateAnswerRequest answerRequest = new CreateAnswerRequest();
                answerRequest.setAnswerText(record.get("answer_text"));
                answerRequest.setIsCorrect(Boolean.parseBoolean(record.get("is_correct")));
                answerRequest.setOrderIndex(Integer.parseInt(record.get("order_index_answer")));

                // Add answer to question
                questionRequest.getAnswers().add(answerRequest);

                // Add question to exercise if not exists
                if (!exerciseRequest.getQuestions().contains(questionRequest)) {
                    exerciseRequest.getQuestions().add(questionRequest);
                }
            }

            return new ArrayList<>(exerciseMap.values());
        } catch (IOException e) {
            log.error("Error parsing CSV file", e);
            throw new InvalidCsvFormatException("Error parsing CSV file: " + e.getMessage());
        }
    }

    public static byte[] convertToCsv(List<Exercise> exercises) {
        if (questionService == null || answerService == null) {
            throw new IllegalStateException("QuestionService and AnswerService must be set before using convertToCsv");
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader(HEADERS)
                     .build())) {

            for (Exercise exercise : exercises) {
                // Get questions for this exercise
                List<Question> questions = questionService.findByExerciseId(exercise.getId().intValue());
                
                for (Question question : questions) {
                    // Get answers for this question
                    List<Answer> answers = answerService.findByQuestionId(question.getId());
                    
                    for (Answer answer : answers) {
                        csvPrinter.printRecord(
                            exercise.getId(), // exercise_key
                            exercise.getTitle(), // exercise_title
                            exercise.getDescription(), // exercise_description
                            exercise.getTopicId(), // topic_id
                            exercise.getLevelId(), // level_id
                            exercise.getExerciseTypeId(), // exercise_type_id
                            exercise.getTimeLimit(), // time_limit
                            exercise.getTotalQuestions(), // total_questions
                            exercise.getPassingScore(), // passing_score
                            exercise.getIsActive(), // is_active
                            question.getId(), // question_key
                            question.getQuestionText(), // question_text
                            question.getQuestionType(), // question_type
                            question.getDifficulty(), // difficulty
                            question.getExplanation(), // explanation
                            question.getOrderIndex(), // order_index
                            answer.getAnswerText(), // answer_text
                            answer.getIsCorrect(), // is_correct
                            answer.getOrderIndex() // order_index_answer
                        );
                    }
                }
            }

            csvPrinter.flush();
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Error converting exercises to CSV", e);
            throw new InvalidCsvFormatException("Error converting exercises to CSV: " + e.getMessage());
        }
    }
} 