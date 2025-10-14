package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for converting times between different time zones
 * and parsing date/time strings.
 */
public class TimeZoneConverter {

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
          .ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
          .ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Converts a LocalDateTime from one timezone to another.
   *
   * @param dateTime   The LocalDateTime to convert
   * @param sourceZone The source timezone
   * @param targetZone The target timezone
   * @return The converted LocalDateTime
   */
  public static LocalDateTime convertDateTime(LocalDateTime dateTime, ZoneId sourceZone,
                                              ZoneId targetZone) {
    if (sourceZone.equals(targetZone)) {
      return dateTime;
    }

    // Convert to ZonedDateTime in source timezone
    ZonedDateTime zonedDateTime = dateTime.atZone(sourceZone);

    // Convert to target timezone
    ZonedDateTime convertedZonedDateTime = zonedDateTime.withZoneSameInstant(targetZone);

    // Convert back to LocalDateTime
    return convertedZonedDateTime.toLocalDateTime();
  }

  /**
   * Parses a string into a LocalDateTime.
   * Handles both date-only and date-time formats.
   *
   * @param dateTimeStr The date/time string to parse
   * @return The parsed LocalDateTime
   * @throws DateTimeParseException if the string cannot be parsed
   */
  public static LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
    if (dateTimeStr.contains("T")) {
      return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
    } else {
      return LocalDate.parse(dateTimeStr, DATE_FORMATTER).atStartOfDay();
    }
  }

  /**
   * Parses a string into a LocalDate.
   *
   * @param dateStr The date string to parse
   * @return The parsed LocalDate
   * @throws DateTimeParseException if the string cannot be parsed
   */
  public static LocalDate parseDate(String dateStr) throws DateTimeParseException {
    return LocalDate.parse(dateStr, DATE_FORMATTER);
  }

  /**
   * Checks if a timezone is valid.
   *
   * @param timezone The timezone string to check
   * @return true if the timezone is valid, false otherwise
   */
  public static boolean isValidTimezone(String timezone) {
    try {
      ZoneId.of(timezone);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Gets a list of all available timezone IDs.
   *
   * @return An array of available timezone IDs
   */
  public static String[] getAvailableTimezones() {
    return ZoneId.getAvailableZoneIds().toArray(new String[0]);
  }
}