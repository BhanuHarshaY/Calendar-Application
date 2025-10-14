package controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import model.IEvent;
import view.IView;

/**
 * Handles the "print events" command, displaying events for a specific date or a date range.
 * Updated to include timezone information and only print days with events.
 */
public class PrintEventsCommand extends AbstractCommand {
  private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private final DateTimeFormatter dateTimeFormatter =
          DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Constructs a PrintEventsCommand instance.
   *
   * @param rawCommand The raw user input command.
   * @param service    The calendar service instance.
   * @param view       The user interface instance.
   */
  public PrintEventsCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the print events command.
   *
   * @return True if events are successfully printed, false otherwise.
   */
  @Override
  public boolean execute() {
    String lower = rawCommand.toLowerCase();

    ZoneId timezone = service.getCalendarManager().getActiveCalendarTimezone();

    if (lower.contains(" on ")) {
      int onPos = rawCommand.indexOf(" on ");
      String dateStr = rawCommand.substring(onPos + 4).trim();
      LocalDate date;
      try {
        date = LocalDate.parse(dateStr, dateFormatter);
      } catch (Exception e) {
        CommandParser.haltWithError(rawCommand, "Invalid date format: " + dateStr, view);
        return false;
      }
      List<IEvent> events = service.getCalendar().getEventsOnDate(date);
      view.showEvents(events, date, timezone);
      return true;
    } else if (lower.startsWith("print events from ")) {
      Pattern rangePattern = Pattern.compile("print events from ([^ ]+) to ([^ ]+)",
              Pattern.CASE_INSENSITIVE);
      Matcher m = rangePattern.matcher(rawCommand);

      if (!m.find()) {
        CommandParser.haltWithError(rawCommand, "Invalid range print events format. "
                + "Expected: print events from <start> to <end>", view);
        return false;
      }

      String startStr = m.group(1);
      String endStr = m.group(2);

      try {
        Temporal startDateTime = LocalDateTime.parse(startStr, dateTimeFormatter);
        Temporal endDateTime = LocalDateTime.parse(endStr, dateTimeFormatter);

        LocalDateTime startLDT = (LocalDateTime) startDateTime;
        LocalDateTime endLDT = (LocalDateTime) endDateTime;

        if (startLDT.toLocalDate().equals(endLDT.toLocalDate())) {
          LocalDate date = startLDT.toLocalDate();
          List<IEvent> events = service.getCalendar().getEventsOnDate(date);
          view.showEvents(events, date, timezone);
        } else {
          LocalDate startDate = startLDT.toLocalDate();
          LocalDate endDate = endLDT.toLocalDate();
          System.out.println("Events from " + startStr + " to " + endStr + " (" + timezone + "):");

          for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            List<IEvent> events = service.getCalendar().getEventsOnDate(d);
            if (!events.isEmpty()) {
              System.out.println("Events on " + d + ":");
              for (IEvent event : events) {
                StringBuilder sb = new StringBuilder();
                sb.append("- ").append(event.getSubject())
                        .append(" (").append(event.getStartDateTime())
                        .append(" to ").append(event.getEndDateTime())
                        .append(" ").append(timezone).append(")");

                if (event.getLocation() != null && !event.getLocation().isEmpty()) {
                  sb.append(", Location: ").append(event.getLocation());
                }

                if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                  sb.append(", Description: ").append(event.getDescription());
                }

                System.out.println(sb);
              }
            }
          }
        }
        return true;
      } catch (Exception e) {
        CommandParser.haltWithError(rawCommand, "Invalid datetime format "
                + "in range query", view);
        return false;
      }
    } else {
      CommandParser.haltWithError(rawCommand, "Print events requires 'on' "
              + "followed by a date"
              + " or a valid range", view);
      return false;
    }
  }
}