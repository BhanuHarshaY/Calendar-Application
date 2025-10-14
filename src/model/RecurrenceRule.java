package model;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;

/**
 * Defines the recurrence rules for generating repeated events in the calendar.
 * Updated to use Temporal interface for more flexible date/time handling.
 * Fixed to properly handle weekday-based recurrence.
 */
public class RecurrenceRule implements IRecurrenceRule {
  private final Temporal startDateTime;
  private final Temporal endDateTime;
  private final String weekdays;
  private final int occurrences;
  private final Temporal untilDateTime;

  /**
   * Constructs a recurrence rule with a specific number of occurrences.
   *
   * @param startDateTime The start datetime of the first occurrence.
   * @param endDateTime   The end datetime of each occurrence.
   * @param weekdays      The recurring weekdays in string format (e.g., "MWR").
   * @param occurrences   The number of occurrences to generate.
   */
  public RecurrenceRule(Temporal startDateTime, Temporal endDateTime, String weekdays,
                        int occurrences) {
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.weekdays = weekdays;
    this.occurrences = occurrences;
    this.untilDateTime = null;
  }

  /**
   * Constructs a recurrence rule that continues until a specified datetime.
   *
   * @param startDateTime The start datetime of the first occurrence.
   * @param endDateTime   The end datetime of each occurrence.
   * @param weekdays      The recurring weekdays in string format (e.g., "MWR").
   * @param untilDateTime The datetime until which the event should repeat.
   */
  public RecurrenceRule(Temporal startDateTime, Temporal endDateTime, String weekdays,
                        Temporal untilDateTime) {
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.weekdays = weekdays;
    this.occurrences = 0; // 0 means use untilDateTime instead
    this.untilDateTime = untilDateTime;
  }

  /**
   * Generates a list of recurring event instances based on the recurrence rule.
   *
   * @param subject           The event subject/title.
   * @param description       The event description.
   * @param location          The event location.
   * @param isPublic          Indicates whether the event is public.
   * @param recurrenceGroupId A unique identifier for the recurrence group.
   * @return A list of generated recurring events.
   */
  @Override
  public List<IEvent> generateOccurrences(String subject, String description, String location,
                                          boolean isPublic, String recurrenceGroupId) {
    List<IEvent> events = new ArrayList<>();
    LocalDateTime current = (LocalDateTime) startDateTime;
    int count = 0;

    // Calculate the duration between start and end times for each occurrence (in minutes)
    long durationMinutes = java.time.Duration.between(current, endDateTime).toMinutes();

    // Keep track of the original start time
    int startHour = current.getHour();
    int startMinute = current.getMinute();

    // Get the initial day of week for the first occurrence
    DayOfWeek firstDayOfWeek = current.getDayOfWeek();

    // If the first day doesn't match any in the pattern, move to the next matching day
    if (!weekdays.contains(dayToString(firstDayOfWeek))) {
      // Find the next matching day
      boolean found = false;
      for (int i = 1; i <= 7; i++) {
        LocalDateTime nextDay = current.plusDays(i);
        if (weekdays.contains(dayToString(nextDay.getDayOfWeek()))) {
          current = nextDay.withHour(startHour).withMinute(startMinute);
          found = true;
          break;
        }
      }

      // If no matching day was found in the next 7 days, return empty list
      if (!found) {
        return events;
      }
    }

    // Now generate all occurrences
    while ((occurrences == 0 || count < occurrences) &&
            (untilDateTime == null || !current.isAfter((LocalDateTime) untilDateTime))) {

      DayOfWeek day = current.getDayOfWeek();
      if (weekdays.contains(dayToString(day))) {
        // Create event with the same time as the original but on this date
        LocalDateTime eventStart = current;
        LocalDateTime eventEnd = eventStart.plusMinutes(durationMinutes);

        IEvent event = new Event(subject, eventStart, eventEnd, location, description, isPublic);
        event.setRecurrenceGroupId(recurrenceGroupId);
        events.add(event);
        count++;

        if (occurrences > 0 && count >= occurrences) {
          break;
        }
      }

      // Move to the next day, keeping the same time
      current = current.plusDays(1).withHour(startHour).withMinute(startMinute);

      // Check if we've reached the until date
      if (untilDateTime != null && current.isAfter((LocalDateTime) untilDateTime)) {
        break;
      }
    }

    return events;
  }

  /**
   * Converts a {@link DayOfWeek} enum to its corresponding single-letter string representation.
   *
   * @param day The {@link DayOfWeek} to convert.
   * @return A single-letter string representing the day (e.g., "M" for Monday).
   * @throws IllegalArgumentException if the provided day is invalid.
   */
  private String dayToString(DayOfWeek day) {
    switch (day) {
      case MONDAY:
        return "M";
      case TUESDAY:
        return "T";
      case WEDNESDAY:
        return "W";
      case THURSDAY:
        return "R";
      case FRIDAY:
        return "F";
      case SATURDAY:
        return "S";
      case SUNDAY:
        return "U";
      default:
        throw new IllegalArgumentException("Invalid day of week");
    }
  }
}