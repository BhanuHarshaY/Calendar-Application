package controller;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import model.IEvent;
import view.IView;

/**
 * Handles the "export cal" command, exporting the calendar to a specified file.
 * Updated to support different export formats and moved export logic to controller.
 */
public class ExportCalCommand extends AbstractCommand {
  private static final Pattern EXPORT_PATTERN = Pattern.compile("export cal\\s+([^\\s]"
                  + "+)(?:\\s+--format\\s+([^\\s]+))?",
          Pattern.CASE_INSENSITIVE);

  /**
   * Constructs an ExportCalCommand instance.
   *
   * @param rawCommand The raw user input command.
   * @param service    The calendar service instance.
   * @param view       The user interface for displaying output.
   */
  public ExportCalCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the export calendar command.
   * Parses the filename and optional format from the command and attempts to export the calendar.
   *
   * @return True if the export is successful, false otherwise.
   */
  @Override
  public boolean execute() {
    Matcher matcher = EXPORT_PATTERN.matcher(rawCommand);

    if (!matcher.find()) {
      CommandParser.haltWithError(rawCommand, "Invalid export cal format. Expected:"
              + " export cal <filename> [--format <format>]", view);
      return false;
    }

    String filename = matcher.group(1);
    String format = matcher.groupCount() > 1 && matcher.group(2) != null ? matcher.group(2)
            .toLowerCase() : "csv";

    try {
      boolean success = exportCalendar(filename, format);
      if (success) {
        view.showInfo("Calendar exported successfully to " + filename);
        return true;
      } else {
        CommandParser.haltWithError(rawCommand, "Failed to export calendar to "
                + filename, view);
        return false;
      }
    } catch (IllegalStateException e) {
      CommandParser.haltWithError(rawCommand, "No active calendar selected", view);
      return false;
    }
  }

  private boolean exportCalendar(String filename, String format) {
    if ("csv".equals(format)) {
      return exportCalendarToCSV(filename);
    } else {
      return exportCalendarToCSV(filename);
    }
  }

  private boolean exportCalendarToCSV(String filename) {
    try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
            new FileOutputStream(filename), StandardCharsets.UTF_8))) {
      writer.println("Subject,Start Date,Start Time,End Date,End Time,All Day Event,Description"
              + ",Location,Calendar,Timezone");

      String calendarName = service.getCalendarManager().getActiveCalendarName();
      ZoneId timezone = service.getCalendarManager().getActiveCalendarTimezone();

      DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

      for (IEvent event : service.getCalendar().getEvents()) {
        String subject = escapeCSV(event.getSubject());
        String description = escapeCSV(event.getDescription());
        String location = escapeCSV(event.getLocation());

        LocalDateTime start = (LocalDateTime) event.getStart();
        LocalDateTime end = (LocalDateTime) event.getEndDateTime();

        if (event.isAllDay()) {
          String dateStr = start.toLocalDate().format(dateFormatter);
          writer.println(String.join(",",
                  subject,
                  dateStr,
                  "",
                  dateStr,
                  "",
                  "TRUE",
                  description,
                  location,
                  escapeCSV(calendarName),
                  timezone.toString()));
        } else {
          String startDate = start.toLocalDate().format(dateFormatter);
          String startTime = start.toLocalTime().format(timeFormatter);
          String endDate = end.toLocalDate().format(dateFormatter);
          String endTime = end.toLocalTime().format(timeFormatter);

          writer.println(String.join(",",
                  subject,
                  startDate,
                  startTime,
                  endDate,
                  endTime,
                  "FALSE",
                  description,
                  location,
                  escapeCSV(calendarName),
                  timezone.toString()));
        }
      }

      return true;
    } catch (IOException e) {
      return false;
    }
  }

  private String escapeCSV(String value) {
    if (value == null) {
      value = "";
    }
    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      value = value.replace("\n", "\\n");

      value = "\"" + value + "\"";
    }
    return value;
  }
}