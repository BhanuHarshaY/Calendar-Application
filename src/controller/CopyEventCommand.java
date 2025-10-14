package controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import model.TimeZoneConverter;
import view.IView;

/**
 * Command handler for copying events between calendars.
 */
public class CopyEventCommand extends AbstractCommand {
  private static final Pattern COPY_SINGLE_EVENT_PATTERN = Pattern.compile(
          "^copy\\s+event\\s+((?:\"[^\"]+\")|(?:\\S+(?:\\s+\\S+)*))\\s+on"
                  + "\\s+(\\S+)\\s+--target\\s+(\\S+)\\s+to\\s+(\\S+)$",
          Pattern.CASE_INSENSITIVE);

  private static final Pattern COPY_EVENTS_ON_DATE_PATTERN = Pattern.compile(
          "^copy\\s+events\\s+on\\s+(\\S+)\\s+--target\\s+(\\S+)\\s+to\\s+(\\S+)$",
          Pattern.CASE_INSENSITIVE);

  private static final Pattern COPY_EVENTS_BETWEEN_PATTERN = Pattern.compile(
          "^copy\\s+events\\s+between\\s+(\\S+)\\s+and\\s+(\\S+)\\s+--target\\s+(\\"
                  + "S+)\\s+to\\s+(\\S+)$",
          Pattern.CASE_INSENSITIVE);

  /**
   * Constructs a CopyEventCommand with the specified parameters.
   *
   * @param rawCommand The raw command string.
   * @param service    The calendar service.
   * @param view       The user interface.
   */
  public CopyEventCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the copy event command based on the input pattern.
   *
   * @return True if successful, false otherwise.
   */
  @Override
  public boolean execute() {
    Matcher singleEventMatcher = COPY_SINGLE_EVENT_PATTERN.matcher(rawCommand);
    Matcher onDateMatcher = COPY_EVENTS_ON_DATE_PATTERN.matcher(rawCommand);
    Matcher betweenMatcher = COPY_EVENTS_BETWEEN_PATTERN.matcher(rawCommand);

    if (singleEventMatcher.find()) {
      return copySingleEvent(singleEventMatcher);
    } else if (onDateMatcher.find()) {
      return copyEventsOnDate(onDateMatcher);
    } else if (betweenMatcher.find()) {
      return copyEventsBetweenDates(betweenMatcher);
    } else {
      CommandParser.haltWithError(rawCommand,
              "Invalid copy command format. Expected one of:\n"
                      + "- copy event <eventName> on <dateString> --target <calendarName> "
                      + "to <dateString>\n" +
                      "- copy events on <dateString> --target <calendarName> to <dateString>\n"
                      + "- copy events between <startDateString> and <endDateString> "
                      + "--target <calendarName> to <dateString>",
              view);
      return false;
    }
  }

  private boolean copySingleEvent(Matcher matcher) {
    String eventName = matcher.group(1);
    if (eventName.startsWith("\"") && eventName.endsWith("\"")) {
      eventName = eventName.substring(1, eventName.length() - 1);
    }

    String sourceDateTimeStr = matcher.group(2);
    String targetCalendarName = matcher.group(3);
    String targetDateTimeStr = matcher.group(4);

    try {
      LocalDateTime sourceDateTime = TimeZoneConverter.parseDateTime(sourceDateTimeStr);
      LocalDateTime targetDateTime = TimeZoneConverter.parseDateTime(targetDateTimeStr);

      boolean success = service.copyEvent(eventName, sourceDateTime, targetCalendarName,
              targetDateTime);
      if (!success) {
        CommandParser.haltWithError(rawCommand,
                "Failed to copy event. Either the event doesn't exist, the target "
                        + "calendar doesn't exist, or there's a conflict",
                view);
        return false;
      }

      view.showInfo("Event \"" + eventName + "\" successfully copied to calendar \""
              + targetCalendarName + "\"");
      return true;
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Invalid date/time format: "
              + e.getMessage(), view);
      return false;
    } catch (IllegalStateException e) {
      CommandParser.haltWithError(rawCommand, "No active calendar selected", view);
      return false;
    }
  }

  private boolean copyEventsOnDate(Matcher matcher) {
    String sourceDateStr = matcher.group(1);
    String targetCalendarName = matcher.group(2);
    String targetDateStr = matcher.group(3);

    try {
      LocalDate sourceDate = TimeZoneConverter.parseDate(sourceDateStr);
      LocalDate targetDate = TimeZoneConverter.parseDate(targetDateStr);

      int copied = service.copyEventsOnDate(sourceDate, targetCalendarName, targetDate);
      if (copied == 0) {
        view.showInfo("No events were copied. Either no events exist on the source date or"
                + " all had conflicts");
        return true;
      }

      view.showInfo(copied + " event(s) successfully copied to calendar \"" + targetCalendarName
              + "\"");
      return true;
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Invalid date format: " + e.getMessage(),
              view);
      return false;
    } catch (IllegalStateException e) {
      CommandParser.haltWithError(rawCommand, "No active calendar selected", view);
      return false;
    }
  }

  private boolean copyEventsBetweenDates(Matcher matcher) {
    String startDateStr = matcher.group(1);
    String endDateStr = matcher.group(2);
    String targetCalendarName = matcher.group(3);
    String targetStartDateStr = matcher.group(4);

    try {
      LocalDate startDate = TimeZoneConverter.parseDate(startDateStr);
      LocalDate endDate = TimeZoneConverter.parseDate(endDateStr);
      LocalDate targetStartDate = TimeZoneConverter.parseDate(targetStartDateStr);

      if (endDate.isBefore(startDate)) {
        CommandParser.haltWithError(rawCommand, "End date cannot be before start date",
                view);
        return false;
      }

      int copied = service.copyEventsBetweenDates(startDate, endDate, targetCalendarName,
              targetStartDate);
      if (copied == 0) {
        view.showInfo("No events were copied. Either no events exist in the source date "
                + "range or all had conflicts");
        return true;
      }

      view.showInfo(copied + " event(s) successfully copied to calendar \"" + targetCalendarName
              + "\"");
      return true;
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Invalid date format: " + e.getMessage(),
              view);
      return false;
    } catch (IllegalStateException e) {
      CommandParser.haltWithError(rawCommand, "No active calendar selected", view);
      return false;
    }
  }
}