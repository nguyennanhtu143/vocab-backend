package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.progress.AccuracyFilterRequest;
import com.olh.vocablearning.dto.request.progress.ActivityFilterRequest;
import com.olh.vocablearning.dto.request.progress.ProgressLearningStatisticRequest;
import com.olh.vocablearning.dto.response.progress.*;
import com.olh.vocablearning.repository.FlashcardSessionCardRepository;
import com.olh.vocablearning.repository.FlashcardSessionRepository;
import com.olh.vocablearning.service.ProgressService;
import com.olh.vocablearning.service.UserService;
import com.olh.vocablearning.service.VocabularyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {
  private final FlashcardSessionCardRepository flashcardSessionCardRepository;
  private final UserService userService;
  @Value("${spring.datasource.url}")
  private String datasourceUrl;
  private final FlashcardSessionRepository flashcardSessionRepository;
  private final VocabularyService vocabularyService;

  private static final Map<DayOfWeek, String> DAY_LABELS = new HashMap<>();

  static {
    DAY_LABELS.put(DayOfWeek.MONDAY, "T2");
    DAY_LABELS.put(DayOfWeek.TUESDAY, "T3");
    DAY_LABELS.put(DayOfWeek.WEDNESDAY, "T4");
    DAY_LABELS.put(DayOfWeek.THURSDAY, "T5");
    DAY_LABELS.put(DayOfWeek.FRIDAY, "T6");
    DAY_LABELS.put(DayOfWeek.SATURDAY, "T7");
    DAY_LABELS.put(DayOfWeek.SUNDAY, "CN");
  }

  @Override
  public Long countTotalLearnedWords() {
    log.info("(countTotalLearnedWords) Counting total learned words");

    Integer userId = getCurrentUserId();

    return flashcardSessionCardRepository.countTotalLearnedWords(userId);
  }

  @Override
  public Long countWordsLearnedToday() {
    log.info("(countWordsLearnedToday) Counting words learned today");

    Integer userId = getCurrentUserId();

    LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
    LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

    // Convert LocalDateTime to millisecond timestamps
    long startTimestamp = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    long endTimestamp = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

    return flashcardSessionCardRepository.countWordsLearnedToday(startTimestamp, endTimestamp, userId);
  }

  @Override
  public Long countCompletedDecks() {
    log.info("(countCompletedDecks) Counting completed flashcard decks");

    Integer userId = getCurrentUserId();

    return flashcardSessionCardRepository.countCompletedDecks(userId);
  }

  @Override
  public Long countTotalDecks() {
    log.info("(countTotalDecks) Counting total flashcard decks");

    Integer userId = getCurrentUserId();

    return flashcardSessionCardRepository.countTotalDecks(userId);
  }

  @Override
  public Long calculateTotalStudyTimeThisMonth() {
    Integer userId = getCurrentUserId();
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
    LocalDateTime endOfMonth = startOfMonth.plusMonths(1);

    Long totalMilliseconds = flashcardSessionCardRepository.calculateTotalStudyTimeThisMonth(
          userId,
          startOfMonth.toEpochSecond(ZoneOffset.UTC) * 1000,
          endOfMonth.toEpochSecond(ZoneOffset.UTC) * 1000
    );

    //Trả về giây
    return totalMilliseconds / 1000;
  }

  @Override
  public Long calculateStudyTimeToday() {
    Integer userId = getCurrentUserId();
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0).withNano(0);
    LocalDateTime endOfDay = startOfDay.plusDays(1);

    Long totalMilliseconds = flashcardSessionCardRepository.calculateStudyTimeToday(
          userId,
          startOfDay.toEpochSecond(ZoneOffset.UTC) * 1000,
          endOfDay.toEpochSecond(ZoneOffset.UTC) * 1000
    );

    //Trả về giây
    return totalMilliseconds / 1000;
  }

  @Override
  public ActivityResponse getActivityByMonth(ActivityFilterRequest request) {
    Integer userId = getCurrentUserId();
    int year = request.getYear();
    int month = request.getMonth();
    LocalDate startDate = LocalDate.of(year, month, 1);
    LocalDate endDate = startDate.plusMonths(1);
    long startOfMonth = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    long endOfMonth = endDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() ;

    List<Object[]> results = null;
    if (datasourceUrl.contains("postgresql")) {
      results = flashcardSessionCardRepository.getDailyStudyTimeByMonthAndYearPostgres(userId, startOfMonth, endOfMonth);
    } else if (datasourceUrl.contains("mysql")) {
      results = flashcardSessionCardRepository.getDailyStudyTimeByMonthAndYearMysql(userId, startOfMonth, endOfMonth);
    }

    int daysInMonth = startDate.lengthOfMonth();
    int[] studyTimes = new int[daysInMonth + 1]; // 1-based index
    assert results != null;
    for (Object[] obj : results) {
      int day = ((Number) obj[0]).intValue();
      int totalMs = ((Number) obj[1]).intValue();
      studyTimes[day] = (int) Math.round(totalMs / 1000.0); // ms -> giây
    }
    List<ActivityDayResponse> activities = new ArrayList<>();
    for (int d = 1; d <= daysInMonth; d++) {
      activities.add(new ActivityDayResponse(d, studyTimes[d]));
    }
    ActivityResponse response = new ActivityResponse();
    response.setActivities(activities);
    return response;
  }

  @Override
  public AccuracyResponse getAccuracyByTopic(AccuracyFilterRequest request) {
    Integer userId = getCurrentUserId();

    return flashcardSessionCardRepository.countAccuracyByTopic(userId, request.getTopicId());
  }

  @Override
  @Transactional(readOnly = true)
  public ProgressLearningStatisticResponse getLearningStatistic(ProgressLearningStatisticRequest request) {
    Integer userId = getCurrentUserId();
    String type = request.getType();
    int year = request.getYear() != null ? request.getYear() : LocalDate.now().getYear();
    int month = request.getMonth() != null ? request.getMonth() : LocalDate.now().getMonthValue();
    Integer week = request.getWeek();
    List<ProgressLearningStatisticItem> items = new ArrayList<>();

    if ("week".equalsIgnoreCase(type)) {
      LocalDate now = LocalDate.now();
      int weekOfMonth;
      if (week != null) {
        weekOfMonth = week;
      } else {
        LocalDate today = (request.getYear() != null && request.getMonth() != null) ? LocalDate.of(year, month, now.getDayOfMonth()) : now;
        weekOfMonth = (today.getDayOfMonth() - 1) / 7 + 1;
      }
      LocalDate firstDayOfMonth = LocalDate.of(year, month, 1);
      LocalDate weekStart = firstDayOfMonth.plusDays((weekOfMonth - 1) * 7);
      if (weekStart.getMonthValue() != month)
        weekStart = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
      LocalDate weekEnd = weekStart.plusDays(6);
      if (weekEnd.getMonthValue() != month) weekEnd = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
      long start = weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
      long end = weekEnd.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
      List<Object[]> results = flashcardSessionCardRepository.countLearnedByDayOfWeek(start, end, userId.longValue());

      // Tạo danh sách các ngày trong tuần theo thứ tự từ thứ 2 đến CN
      List<LocalDate> daysInWeek = new ArrayList<>();
      LocalDate currentDay = weekStart;
      while (!currentDay.isAfter(weekEnd)) {
        daysInWeek.add(currentDay);
        currentDay = currentDay.plusDays(1);
      }

      // Sắp xếp lại theo thứ tự T2->CN
      daysInWeek.sort((d1, d2) -> {
        int day1 = d1.getDayOfWeek().getValue();
        int day2 = d2.getDayOfWeek().getValue();
        return Integer.compare(day1 == 7 ? 0 : day1, day2 == 7 ? 0 : day2);
      });

      // Build response items theo thứ tự đã sắp xếp
      for (LocalDate d : daysInWeek) {
        String label = DAY_LABELS.get(d.getDayOfWeek());
        String dateStr = d.toString();
        Long value = 0L;
        for (Object[] row : results) {
          if (row[0].toString().equals(dateStr)) {
            value = ((Number) row[1]).longValue();
            break;
          }
        }
        items.add(new ProgressLearningStatisticItem(label, value));
      }
    } else if ("month".equalsIgnoreCase(type)) {
      // Thống kê theo tuần trong tháng
      LocalDate firstDay = LocalDate.of(year, month, 1);
      LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());
      long start = firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
      long end = lastDay.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
      List<Object[]> results = flashcardSessionCardRepository.countLearnedByWeekOfMonth(start, end, userId.longValue());
      // Build labels: Tuần 1, Tuần 2, ...
      int weekCount = firstDay.lengthOfMonth() / 7 + (firstDay.lengthOfMonth() % 7 == 0 ? 0 : 1);
      for (int i = 1; i <= 5; i++) {
        String label = "Tuần " + i;
        Long value = 0L;
        for (Object[] row : results) {
          if (((Number) row[0]).intValue() == i) {
            value = ((Number) row[1]).longValue();
            break;
          }
        }
        items.add(new ProgressLearningStatisticItem(label, value));
      }
    } else if ("year".equalsIgnoreCase(type)) {
      // Thống kê theo tháng trong năm
      LocalDate firstDay = LocalDate.of(year, 1, 1);
      LocalDate lastDay = LocalDate.of(year, 12, 31);
      long start = firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
      long end = lastDay.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
      List<Object[]> results = flashcardSessionCardRepository.countLearnedByMonthOfYear(start, end, userId.longValue());
      for (int i = 1; i <= 12; i++) {
        String label = "Tháng " + i;
        Long value = 0L;
        for (Object[] row : results) {
          if (((Number) row[0]).intValue() == i) {
            value = ((Number) row[1]).longValue();
            break;
          }
        }
        items.add(new ProgressLearningStatisticItem(label, value));
      }
    }
    return new ProgressLearningStatisticResponse(items);
  }

  @Override
  @Transactional(readOnly = true)
  public ProgressLearningStatisticResponse getDeckLearningStatistic(ProgressLearningStatisticRequest request) {
    Integer userId = getCurrentUserId();
    String type = request.getType();
    int year = request.getYear() != null ? request.getYear() : LocalDate.now().getYear();
    int month = request.getMonth() != null ? request.getMonth() : LocalDate.now().getMonthValue();
    Integer week = request.getWeek();
    List<ProgressLearningStatisticItem> items = new ArrayList<>();

    if ("week".equalsIgnoreCase(type)) {
      LocalDate now = LocalDate.now();
      int weekOfMonth;
      if (week != null) {
        weekOfMonth = week;
      } else {
        LocalDate today = (request.getYear() != null && request.getMonth() != null) ? LocalDate.of(year, month, now.getDayOfMonth()) : now;
        weekOfMonth = (today.getDayOfMonth() - 1) / 7 + 1;
      }
      LocalDate firstDayOfMonth = LocalDate.of(year, month, 1);
      LocalDate weekStart = firstDayOfMonth.plusDays((weekOfMonth - 1) * 7);
      if (weekStart.getMonthValue() != month)
        weekStart = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
      LocalDate weekEnd = weekStart.plusDays(6);
      if (weekEnd.getMonthValue() != month) weekEnd = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
      long start = weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
      long end = weekEnd.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
      List<Object[]> results = flashcardSessionRepository.countLearnedDeckByDayOfWeek(start, end, userId.longValue());

      // Tạo danh sách các ngày trong tuần theo thứ tự từ thứ 2 đến CN
      List<LocalDate> daysInWeek = new ArrayList<>();
      LocalDate currentDay = weekStart;
      while (!currentDay.isAfter(weekEnd)) {
        daysInWeek.add(currentDay);
        currentDay = currentDay.plusDays(1);
      }

      // Sắp xếp lại theo thứ tự T2->CN
      daysInWeek.sort((d1, d2) -> {
        int day1 = d1.getDayOfWeek().getValue();
        int day2 = d2.getDayOfWeek().getValue();
        return Integer.compare(day1 == 7 ? 0 : day1, day2 == 7 ? 0 : day2);
      });

      // Build response items theo thứ tự đã sắp xếp
      for (LocalDate d : daysInWeek) {
        String label = DAY_LABELS.get(d.getDayOfWeek());
        String dateStr = d.toString();
        Long value = 0L;
        for (Object[] row : results) {
          if (row[0].toString().equals(dateStr)) {
            value = ((Number) row[1]).longValue();
            break;
          }
        }
        items.add(new ProgressLearningStatisticItem(label, value));
      }
    } else if ("month".equalsIgnoreCase(type)) {
      LocalDate firstDay = LocalDate.of(year, month, 1);
      LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());
      long start = firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
      long end = lastDay.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
      List<Object[]> results = flashcardSessionRepository.countLearnedDeckByWeekOfMonth(start, end, userId.longValue());
      for (int i = 1; i <= 5; i++) {
        String label = "Tuần " + i;
        Long value = 0L;
        for (Object[] row : results) {
          if (((Number) row[0]).intValue() == i) {
            value = ((Number) row[1]).longValue();
            break;
          }
        }
        items.add(new ProgressLearningStatisticItem(label, value));
      }
    } else if ("year".equalsIgnoreCase(type)) {
      LocalDate firstDay = LocalDate.of(year, 1, 1);
      LocalDate lastDay = LocalDate.of(year, 12, 31);
      long start = firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
      long end = lastDay.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
      List<Object[]> results = flashcardSessionRepository.countLearnedDeckByMonthOfYear(start, end, userId.longValue());
      for (int i = 1; i <= 12; i++) {
        String label = "Tháng " + i;
        Long value = 0L;
        for (Object[] row : results) {
          if (((Number) row[0]).intValue() == i) {
            value = ((Number) row[1]).longValue();
            break;
          }
        }
        items.add(new ProgressLearningStatisticItem(label, value));
      }
    }
    return new ProgressLearningStatisticResponse(items);
  }

  @Override
  public Long countTodayLearnedVocabularies() {
    Integer userId = getCurrentUserId();
    LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
    LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

    long startTimestamp = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    long endTimestamp = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

    return flashcardSessionCardRepository.countWordsLearnedToday(startTimestamp, endTimestamp, userId);
  }

  @Override
  public Long countTodayLearnedDecks() {
    Integer userId = getCurrentUserId();
    LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
    LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

    long startTimestamp = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    long endTimestamp = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

    return flashcardSessionRepository.countLearnedDecksForToday(userId.longValue(), startTimestamp, endTimestamp);
  }
}