package com.olh.vocablearning.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DateUtils {
  private static final DateTimeFormatter YYYY_MM_DD_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter YYYY_MM_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");
  private static final DateTimeFormatter MM_DD_YYYY_HH_MM_SS_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
  private static final String TIMEZONE_UTC7 = "Asia/Ho_Chi_Minh";


  public static String getCurrentDateString() {
    return LocalDate.now().toString();
  }

  public static long convertToMillisSecond(String dateTime) {
    try {
      LocalDate localDate = LocalDate.parse(dateTime, YYYY_MM_DD_FORMAT);
      return localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    } catch (Exception e) {
      throw new IllegalArgumentException(e);
    }
  }

  public static long getMillisSecond() {
    return Calendar.getInstance().getTimeInMillis();
  }

  public static Long getStartOfDayInTimestamp(String dateFrom) {
    if (dateFrom == null) return null;
    try {
      LocalDate date = LocalDate.parse(dateFrom, YYYY_MM_DD_FORMAT);
      LocalDateTime endOfDay = date.atTime(0, 0, 0);
      return endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  public static Long getEndOfDayInTimestamp(String dateTo) {
    if (dateTo == null) return null;
    try {
      LocalDate date = LocalDate.parse(dateTo, YYYY_MM_DD_FORMAT);
      LocalDateTime endOfDay = date.atTime(23, 59, 59);
      return endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  public static String convertTimestampToDateTime(long timestampMillis) {
    LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestampMillis), ZoneId.systemDefault());
    return MM_DD_YYYY_HH_MM_SS_FORMAT.format(dateTime);
  }

  public static String getStartTimeOfDayInString() {
    LocalDate currentDate = LocalDate.now();
    LocalTime startTime = LocalTime.MIN;
    LocalDateTime startOfDay = LocalDateTime.of(currentDate, startTime);

    return startOfDay.format(MM_DD_YYYY_HH_MM_SS_FORMAT);
  }

  public static String getStartTimeOfDayInString(int year, int month, int day) {
    LocalDate date = LocalDate.of(year, month, day);
    LocalTime startTime = LocalTime.MIN;
    LocalDateTime startOfDay = LocalDateTime.of(date, startTime);

    return startOfDay.format(MM_DD_YYYY_HH_MM_SS_FORMAT);
  }

  public static String getSpecificTimeOfDayInString(int year, int month, int day, int hour) {
    LocalDate date = LocalDate.of(year, month, day);
    LocalTime time = LocalTime.of(hour, 0, 0);
    LocalDateTime specificTimeOfDay = LocalDateTime.of(date, time);

    return specificTimeOfDay.format(MM_DD_YYYY_HH_MM_SS_FORMAT);
  }

  public static String getEndTimeOfDayInString() {
    LocalDate currentDate = LocalDate.now();
    LocalTime endTime = LocalTime.MAX;
    LocalDateTime endOfDay = LocalDateTime.of(currentDate, endTime);

    return endOfDay.format(MM_DD_YYYY_HH_MM_SS_FORMAT);
  }

  public static long convertLocalDateToTimestamp(LocalDate date) {
    if (date == null) {
      return 0L;
    }
    return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
  }

  public static LocalDate convertTimestampToLocalDate(long timestamp) {
    if (timestamp == 0L) {
      return null;
    }
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate();
  }

  public static String convertTimestampToDateString(long timestamp) {
    if (timestamp == 0L) {
      return null;
    }
    LocalDate date = convertTimestampToLocalDate(timestamp);
    return date.format(YYYY_MM_DD_FORMAT);
  }

  public static long convertDateStringToTimestamp(String dateString) {
    if (dateString == null || dateString.isEmpty()) {
      return 0L;
    }
    try {
      LocalDate date = LocalDate.parse(dateString, YYYY_MM_DD_FORMAT);
      return convertLocalDateToTimestamp(date);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date format. Expected format: yyyy-MM-dd");
    }
  }

  public static Long convertLocalDateToLong(LocalDate date) {
    if (date == null) {
      return null;
    }
    return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
  }

  public static LocalDate convertLongToLocalDate(Long timestamp) {
    if (timestamp == null) {
      return null;
    }
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate();
  }

  public static Long convertLocalDateTimeToLong(LocalDateTime dateTime) {
    if (dateTime == null) {
      return null;
    }
    return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
  }

  public static LocalDateTime convertLongToLocalDateTime(Long timestamp) {
    if (timestamp == null) {
      return null;
    }
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime();
  }

  public static Long getStartOfDayInLong(LocalDate date) {
    if (date == null) {
      return null;
    }
    return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
  }

  public static Long getEndOfDayInLong(LocalDate date) {
    if (date == null) {
      return null;
    }
    return date.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
  }

  public static Long dateToTimestamp(Date date) {
    if (date == null) {
      return null;
    }
    return date.getTime();
  }

  public static Long getStartOfDay(Date date) {
    if (date == null) {
      return null;
    }
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    calendar.set(Calendar.HOUR_OF_DAY, 0);
    calendar.set(Calendar.MINUTE, 0);
    calendar.set(Calendar.SECOND, 0);
    calendar.set(Calendar.MILLISECOND, 0);
    return calendar.getTimeInMillis();
  }


  public static Long getEndOfDay(Date date) {
    if (date == null) {
      return null;
    }
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    calendar.set(Calendar.HOUR_OF_DAY, 23);
    calendar.set(Calendar.MINUTE, 59);
    calendar.set(Calendar.SECOND, 59);
    calendar.set(Calendar.MILLISECOND, 999);
    return calendar.getTimeInMillis();
  }
}
