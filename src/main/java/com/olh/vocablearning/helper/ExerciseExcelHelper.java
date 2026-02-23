package com.olh.vocablearning.helper;

import com.olh.vocablearning.dto.exercise.request.CreateExerciseRequest;
import com.olh.vocablearning.dto.exercise.request.CreateQuestionRequest;
import com.olh.vocablearning.dto.exercise.request.CreateAnswerRequest;
import com.olh.vocablearning.entity.exercise.Exercise;
import com.olh.vocablearning.entity.exercise.Question;
import com.olh.vocablearning.entity.exercise.Answer;
import com.olh.vocablearning.exception.InvalidExcelFormatException;
import com.olh.vocablearning.service.QuestionService;
import com.olh.vocablearning.service.AnswerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ExerciseExcelHelper {
    private static final String[] HEADERS = {
        "exercise_key", "exercise_title", "exercise_description", "topic_id", "level_id", 
        "exercise_type_id", "time_limit", "total_questions", "passing_score", "is_active",
        "question_key", "question_text", "question_type", "difficulty", "explanation", 
        "order_index", "answer_text", "is_correct", "order_index_answer"
    };

    private static QuestionService questionService;
    private static AnswerService answerService;

    public static void setServices(QuestionService questionService, AnswerService answerService) {
        ExerciseExcelHelper.questionService = questionService;
        ExerciseExcelHelper.answerService = answerService;
    }

    public static List<CreateExerciseRequest> parseExcelFile(MultipartFile file) {
        log.info("start parsing excel file");

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Map<String, CreateExerciseRequest> exerciseMap = new HashMap<>();
            Map<String, Map<String, CreateQuestionRequest>> questionMap = new HashMap<>();

            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String exerciseKey = getCellValueAsString(row.getCell(0));
                String questionKey = getCellValueAsString(row.getCell(10));

                // Create or get exercise
                CreateExerciseRequest exerciseRequest = exerciseMap.computeIfAbsent(exerciseKey, k -> {
                    CreateExerciseRequest request = new CreateExerciseRequest();
                    request.setTitle(getCellValueAsString(row.getCell(1)));
                    request.setDescription(getCellValueAsString(row.getCell(2)));
                    request.setTopicId(parseInt(getCellValueAsString(row.getCell(3))));
                    request.setLevelId(parseInt(getCellValueAsString(row.getCell(4))));
                    request.setExerciseTypeId(parseInt(getCellValueAsString(row.getCell(5))));
                    request.setTimeLimit(parseInt(getCellValueAsString(row.getCell(6))));
                    request.setTotalQuestions(parseInt(getCellValueAsString(row.getCell(7))));
                    request.setPassingScore(parseInt(getCellValueAsString(row.getCell(8))));
                    request.setIsActive(parseBoolean(getCellValueAsString(row.getCell(9))));
                    request.setQuestions(new ArrayList<>());
                    return request;
                });

                // Create or get question map for this exercise
                Map<String, CreateQuestionRequest> exerciseQuestions = questionMap.computeIfAbsent(exerciseKey, k -> new HashMap<>());

                // Create or get question
                CreateQuestionRequest questionRequest = exerciseQuestions.computeIfAbsent(questionKey, k -> {
                    CreateQuestionRequest request = new CreateQuestionRequest();
                    request.setQuestionText(getCellValueAsString(row.getCell(11)));
                    request.setQuestionType(getCellValueAsString(row.getCell(12)));
                    request.setDifficulty(getCellValueAsString(row.getCell(13)));
                    request.setExplanation(getCellValueAsString(row.getCell(14)));
                    request.setOrderIndex(parseInt(getCellValueAsString(row.getCell(15))));
                    request.setAnswers(new ArrayList<>());
                    return request;
                });

                // Create answer
                CreateAnswerRequest answerRequest = new CreateAnswerRequest();
                answerRequest.setAnswerText(getCellValueAsString(row.getCell(16)));
                answerRequest.setIsCorrect(parseBoolean(getCellValueAsString(row.getCell(17))));
                answerRequest.setOrderIndex(parseInt(getCellValueAsString(row.getCell(18))));

                // Add answer to question
                questionRequest.getAnswers().add(answerRequest);

                // Add question to exercise if not exists
                if (!exerciseRequest.getQuestions().contains(questionRequest)) {
                    exerciseRequest.getQuestions().add(questionRequest);
                }
            }

            return new ArrayList<>(exerciseMap.values());
        } catch (IOException e) {
            log.error("Error parsing Excel file", e);
            throw new InvalidExcelFormatException("Error parsing Excel file: " + e.getMessage());
        }
    }

    public static byte[] convertToExcel(List<Exercise> exercises) {
        if (questionService == null || answerService == null) {
            throw new IllegalStateException("QuestionService and AnswerService must be set before using convertToExcel");
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Exercises");

            // Create header row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
            }

            int rowNum = 1;
            for (Exercise exercise : exercises) {
                List<Question> questions = questionService.findByExerciseId(exercise.getId().intValue());
                
                for (Question question : questions) {
                    List<Answer> answers = answerService.findByQuestionId(question.getId());
                    
                    // Nếu không có đáp án nào, vẫn tạo một dòng cho câu hỏi
                    if (answers.isEmpty()) {
                        Row row = sheet.createRow(rowNum++);
                        fillExerciseData(row, exercise);
                        fillQuestionData(row, question);
                        // Để trống các cột đáp án
                        row.createCell(16).setCellValue("");
                        row.createCell(17).setCellValue(false);
                        row.createCell(18).setCellValue(0);
                    } else {
                        // Nếu có đáp án, tạo dòng cho mỗi đáp án
                        for (Answer answer : answers) {
                            Row row = sheet.createRow(rowNum++);
                            fillExerciseData(row, exercise);
                            fillQuestionData(row, question);
                            fillAnswerData(row, answer);
                        }
                    }
                }
            }

            // Auto-size columns
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("Error converting exercises to Excel", e);
            throw new InvalidExcelFormatException("Error converting exercises to Excel: " + e.getMessage());
        }
    }

    private static void fillExerciseData(Row row, Exercise exercise) {
        row.createCell(0).setCellValue(exercise.getId() != null ? exercise.getId().toString() : "");
        row.createCell(1).setCellValue(exercise.getTitle() != null ? exercise.getTitle() : "");
        row.createCell(2).setCellValue(exercise.getDescription() != null ? exercise.getDescription() : "");
        row.createCell(3).setCellValue(exercise.getTopicId() != null ? exercise.getTopicId() : 0);
        row.createCell(4).setCellValue(exercise.getLevelId() != null ? exercise.getLevelId() : 0);
        row.createCell(5).setCellValue(exercise.getExerciseTypeId() != null ? exercise.getExerciseTypeId() : 0);
        row.createCell(6).setCellValue(exercise.getTimeLimit() != null ? exercise.getTimeLimit() : 0);
        row.createCell(7).setCellValue(exercise.getTotalQuestions() != null ? exercise.getTotalQuestions() : 0);
        row.createCell(8).setCellValue(exercise.getPassingScore() != null ? exercise.getPassingScore() : 0);
        row.createCell(9).setCellValue(exercise.getIsActive() != null ? exercise.getIsActive() : false);
    }

    private static void fillQuestionData(Row row, Question question) {
        row.createCell(10).setCellValue(question.getId() != null ? question.getId().toString() : "");
        row.createCell(11).setCellValue(question.getQuestionText() != null ? question.getQuestionText() : "");
        row.createCell(12).setCellValue(question.getQuestionType() != null ? question.getQuestionType() : "");
        row.createCell(13).setCellValue(question.getDifficulty() != null ? question.getDifficulty().name() : "");
        row.createCell(14).setCellValue(question.getExplanation() != null ? question.getExplanation() : "");
        row.createCell(15).setCellValue(question.getOrderIndex() != null ? question.getOrderIndex() : 0);
    }

    private static void fillAnswerData(Row row, Answer answer) {
        row.createCell(16).setCellValue(answer.getAnswerText() != null ? answer.getAnswerText() : "");
        row.createCell(17).setCellValue(answer.getIsCorrect() != null ? answer.getIsCorrect() : false);
        row.createCell(18).setCellValue(answer.getOrderIndex() != null ? answer.getOrderIndex() : 0);
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private static Integer parseInt(String value) {
        try {
            return value != null && !value.trim().isEmpty() ? Integer.parseInt(value.trim()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static Boolean parseBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        String trimmedValue = value.trim().toLowerCase();
        return trimmedValue.equals("true") || trimmedValue.equals("1") || trimmedValue.equals("yes");
    }
} 