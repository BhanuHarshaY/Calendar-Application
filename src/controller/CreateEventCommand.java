package controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import model.IEvent;
import model.RecurrenceRule;
import view.IView;

/**
 * Command handler for creating calendar events.
 * Updated to always decline on conflict per new requirements.
 * Modified to support subjects without quotes.
 * Fixed to properly handle recurring events.
 */
public class CreateEventCommand extends AbstractCommand {
  private static final Pattern SUBJECT_PATTERN = Pattern.compile(
          "create event\\s+([^\\s][^\\s]*(?:\\s+[^\\s][^\\s]*)*)\\s+(?:on|from)"
  );
  private static final Pattern DESC_PATTERN = Pattern.compile("with\\s+description\\s"
          + "+\"([^\"]*)\"", Pattern.CASE_INSENSITIVE);
  private static final Pattern LOC_PATTERN = Pattern.compile("with\\s+location\\s+\"([^\""
          + "]*)\"", Pattern.CASE_INSENSITIVE);
  private static final Pattern RECURRING_COUNT_PATTERN = Pattern.compile(
          "create event\\s+([^\\s][^\\s]*(?:\\s+[^\\s][^\\s]*)*)\\s+on\\s+(\\d{4}-\\d"
                  + "{2}-\\d{2})\\s+repeats\\s+"
                  + "([MTWRFSU]+)\\s+for\\s+(\\d+)\\s+times",
          Pattern.CASE_INSENSITIVE);
  private static final Pattern RECURRING_UNTIL_PATTERN = Pattern.compile(
          "create event\\s+([^\\s][^\\s]*(?:\\s+[^\\s][^\\s]*)*)\\s+on\\s+(\\d{4}-\\d{"
                  + "2}-\\d{2}(?:T\\d{2}:\\d{2})?)\\s+repeats\\s+"
                  + "([MTWRFSU]+)\\s+until\\s+([0-9-T:]+)",
          Pattern.CASE_INSENSITIVE);
  private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private final DateTimeFormatter dateTimeFormatter =
          DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Constructs a CreateEventCommand with the specified command string and dependencies.
   *
   * @param rawCommand The raw command string to process
   * @param service    CalendarService for business logic
   * @param view       IView for user interaction
   */
  public CreateEventCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the event creation command by parsing parameters and creating appropriate events.
   * Handles recurring events, all-day events, and time-specific events.
   * Updated to always decline events on conflict per new requirements.
   *
   * @return true if event creation was successful, false otherwise
   */
  @Override
  public boolean execute() {
    String subject = extractSubject();
    if (subject == null) {
      return false;
    }

    String description = extractDescription();

    String location = extractLocation();

    if (isRecurringEventWithOccurrences()) {
      return handleRecurringEventWithOccurrences(subject, description, location);
    } else if (isRecurringEventWithUntilDate()) {
      return handleRecurringEventWithUntilDate(subject, description, location);
    } else if (isAllDayEvent()) {
      return handleAllDayEvent(subject, description, location);
    } else if (isTimeSpecificEvent()) {
      return handleTimeSpecificEvent(subject, description, location);
    } else {
      CommandParser.haltWithError(rawCommand,
              "Reason:Invalid event creation format. " +
                      "Expected either 'on <date>' or 'from <start> to <end>'", view);
      return false;
    }
  }

  private String extractSubject() {
    Matcher subjectMatcher = SUBJECT_PATTERN.matcher(rawCommand);
    if (subjectMatcher.find()) {
      String subject = subjectMatcher.group(1).trim();
      if (subject.startsWith("\"") && subject.endsWith("\"") && subject.length() >= 2) {
        subject = subject.substring(1, subject.length() - 1).trim();
      }

      if (subject.isEmpty()) {
        CommandParser.haltWithError(rawCommand, "Event subject cannot be empty", view);
        return null;
      }
      return subject;
    }
    CommandParser.haltWithError(rawCommand, "Unable to parse event subject", view);
    return null;
  }

  private String extractDescription() {
    String description = "";
    Matcher descMatcher = DESC_PATTERN.matcher(rawCommand);
    if (descMatcher.find()) {
      description = descMatcher.group(1);
    }
    return description;
  }

  private String extractLocation() {
    String location = "";
    Matcher locMatcher = LOC_PATTERN.matcher(rawCommand);
    if (locMatcher.find()) {
      location = locMatcher.group(1);
    }
    return location;
  }

  private boolean isRecurringEventWithOccurrences() {
    return rawCommand.toLowerCase().contains(" on ")
            && rawCommand.toLowerCase().contains("repeats")
            && rawCommand.toLowerCase().contains(" for ")
            && rawCommand.toLowerCase().matches(".*for\\s+\\d+\\s+times.*");
  }

  private boolean isRecurringEventWithUntilDate() {
    return rawCommand.toLowerCase().contains(" on ")
            && rawCommand.toLowerCase().contains("repeats")
            && rawCommand.toLowerCase().contains("until");
  }

  private boolean isAllDayEvent() {
    return rawCommand.toLowerCase().contains(" on ")
            && !rawCommand.toLowerCase().contains("repeats");
  }

  private boolean isTimeSpecificEvent() {
    return rawCommand.contains(" from ") && rawCommand.contains(" to ");
  }

  private boolean handleRecurringEventWithOccurrences(String subject, String description,
                                                      String location) {
    Matcher matcher = RECURRING_COUNT_PATTERN.matcher(rawCommand);
    if (!matcher.find()) {
      CommandParser.haltWithError(rawCommand,
              "Reason:Invalid recurring all-day event format", view);
      return false;
    }

    String eventName = matcher.group(1);
    String startDateStr = matcher.group(2);
    String weekdays = matcher.group(3).toUpperCase();
    int occurrences = Integer.parseInt(matcher.group(4));
    if (occurrences <= 0) {
      CommandParser.haltWithError(rawCommand, "Reason: Occurrence count must be"
              + " greater than 0", view);
      return false;
    }


    LocalDate startDate;
    try {
      startDate = LocalDate.parse(startDateStr, dateFormatter);
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Reason:Invalid date format", view);
      return false;
    }

    RecurrenceRule rule = new RecurrenceRule(startDate.atStartOfDay(),
            startDate.atStartOfDay().plusDays(1), weekdays, occurrences);

    return createRecurringEvents(rule, eventName, description, location);
  }

  private boolean handleRecurringEventWithUntilDate(String subject, String description,
                                                    String location) {
    Matcher matcher = RECURRING_UNTIL_PATTERN.matcher(rawCommand);
    if (!matcher.find()) {
      CommandParser.haltWithError(rawCommand,
              "Reason:Invalid recurring all-day event format", view);
      return false;
    }

    String eventName = matcher.group(1);
    String startDateStr = matcher.group(2);
    String weekdays = matcher.group(3).toUpperCase();
    String untilDateStr = matcher.group(4);

    LocalDate startDate;
    LocalDateTime untilDateTime;

    try {
      if (startDateStr.contains("T")) {
        LocalDateTime startDateTime = LocalDateTime.parse(startDateStr, dateTimeFormatter);
        startDate = startDateTime.toLocalDate();

        if (untilDateStr.contains("T")) {
          untilDateTime = LocalDateTime.parse(untilDateStr, dateTimeFormatter);
        } else {
          untilDateTime = LocalDate.parse(untilDateStr, dateFormatter).atStartOfDay().plusDays(1);
        }

        int toPos = rawCommand.indexOf(" to ");
        LocalDateTime endDateTime;
        if (toPos > 0) {
          String toPart = rawCommand.substring(toPos + 4).trim();
          String endTimeStr = toPart.split("\\s+")[0];
          endDateTime = LocalDateTime.parse(endTimeStr, dateTimeFormatter);
        } else {
          endDateTime = startDateTime.plusHours(2);
        }

        RecurrenceRule rule = new RecurrenceRule(
                startDateTime,
                endDateTime,
                weekdays,
                untilDateTime);

        return createRecurringEvents(rule, eventName, description, location);
      } else {
        startDate = LocalDate.parse(startDateStr, dateFormatter);

        if (untilDateStr.contains("T")) {
          untilDateTime = LocalDateTime.parse(untilDateStr, dateTimeFormatter);
        } else {
          untilDateTime = LocalDate.parse(untilDateStr, dateFormatter).atStartOfDay().plusDays(1);
        }

        RecurrenceRule rule = new RecurrenceRule(
                startDate.atStartOfDay(),
                startDate.atStartOfDay().plusDays(1),
                weekdays,
                untilDateTime);

        return createRecurringEvents(rule, eventName, description, location);
      }
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Reason:Invalid date format: "
              + e.getMessage(), view);
      return false;
    }
  }

  private boolean createRecurringEvents(RecurrenceRule rule, String eventName,
                                        String description, String location) {
    List<IEvent> recurringEvents = rule.generateOccurrences(eventName,
            description, location, false, "");

    if (recurringEvents.isEmpty()) {
      CommandParser.haltWithError(rawCommand,
              "Reason:No recurring events generated", view);
      return false;
    }

    for (IEvent event : recurringEvents) {
      if (service.getCalendar().hasConflict(event.getStart(), event.getEndDateTime())) {
        view.showError("Failed to create recurring events because at least one occurrence "
                + "conflicts with an existing event.");
        return false;
      }
    }

    for (IEvent event : recurringEvents) {
      service.getCalendar().addEvent(event);
    }

    view.showInfo("Event created successfully");
    return true;
  }

  private boolean handleAllDayEvent(String subject, String description,
                                    String location) {
    int onPos = rawCommand.indexOf(" on ");
    String remaining = rawCommand.substring(onPos + 4).trim();
    String dateStr = remaining.split("\\s+")[0];

    LocalDate date;
    try {
      date = LocalDate.parse(dateStr, dateFormatter);
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand,
              "Reason:Invalid date format: " + dateStr, view);
      return false;
    }

    if (service.getCalendar().hasConflict(date.atStartOfDay(), date.atStartOfDay().plusDays(1))) {
      view.showError("Failed to create event because it conflicts with an existing event.");
      return false;
    }

    boolean success = service.createAllDayEvent(subject, date,
            true, location, description, true);
    if (success) {
      view.showInfo("Event created successfully");
    }
    return success;
  }

  private boolean handleTimeSpecificEvent(String subject, String description,
                                          String location) {
    int fromPos = rawCommand.indexOf(" from ");
    int toPos = rawCommand.indexOf(" to ", fromPos);

    if (fromPos < 0 || toPos < 0 || toPos <= fromPos) {
      CommandParser.haltWithError(rawCommand, "Reason:Invalid time specification;"
              + " expected 'from' and 'to' with valid positions", view);
      return false;
    }

    boolean isRecurring = rawCommand.toLowerCase().contains(" repeats ");

    String startStr = rawCommand.substring(fromPos + 6, toPos).trim();

    String endPart = rawCommand.substring(toPos + 4).trim();
    String endStr = endPart.split("\\s+")[0];

    LocalDateTime start;
    LocalDateTime end;
    try {
      start = LocalDateTime.parse(startStr, dateTimeFormatter);
      end = LocalDateTime.parse(endStr, dateTimeFormatter);
    } catch (Exception e) {
      CommandParser.haltWithError(rawCommand,
              "Reason:Invalid datetime format in 'from/to' specification", view);
      return false;
    }

    if (isRecurring) {
      int repeatsPos = rawCommand.toLowerCase().indexOf(" repeats ");
      if (repeatsPos < 0) {
        CommandParser.haltWithError(rawCommand, "Error parsing recurrence pattern", view);
        return false;
      }

      String repeatPart = rawCommand.substring(repeatsPos + 9).trim();
      String[] parts = repeatPart.split("\\s+", 3);

      if (parts.length < 2) {
        CommandParser.haltWithError(rawCommand, "Invalid recurrence pattern", view);
        return false;
      }

      String weekdays = parts[0].toUpperCase();

      if (parts[1].equalsIgnoreCase("for") && parts.length >= 3) {
        try {
          int occurrences = Integer.parseInt(parts[2].split("\\s+")[0]);
          RecurrenceRule rule = new RecurrenceRule(start, end, weekdays, occurrences);
          return createRecurringEvents(rule, subject, description, location);
        } catch (NumberFormatException e) {
          CommandParser.haltWithError(rawCommand, "Invalid occurrence count in recurrence "
                  + "pattern", view);
          return false;
        }
      } else if (parts[1].equalsIgnoreCase("until") && parts.length >= 3) {
        String untilStr = parts[2].trim();

        try {
          LocalDateTime untilDateTime;
          if (untilStr.contains("T")) {
            untilDateTime = LocalDateTime.parse(untilStr, dateTimeFormatter);
          } else {
            untilDateTime = LocalDate.parse(untilStr, dateFormatter).atStartOfDay().plusDays(1);
          }

          RecurrenceRule rule = new RecurrenceRule(start, end, weekdays, untilDateTime);
          return createRecurringEvents(rule, subject, description, location);
        } catch (DateTimeParseException e) {
          CommandParser.haltWithError(rawCommand, "Invalid date/time format in recurrence "
                  + "end specification: " + e.getMessage(), view);
          return false;
        }
      } else {
        CommandParser.haltWithError(rawCommand, "Invalid recurrence pattern format", view);
        return false;
      }
    } else {
      if (service.getCalendar().hasConflict(start, end)) {
        view.showError("Failed to create event because it conflicts with an existing event.");
        return false;
      }

      boolean success = service.createSingleEvent(subject,
              start, end, true, location, description, false);
      if (success) {
        view.showInfo("Event created successfully");
      }
      return success;
    }
  }
}