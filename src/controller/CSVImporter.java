package controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import model.CalendarService;

/**
 * Utility class for importing and exporting CSV files.
 * Supports the Google Calendar CSV format.
 */
public class CSVImporter {
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
          .ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

  /**
   * Imports events from a CSV file into the active calendar.
   *
   * @param file       The CSV file to import.
   * @param service    The calendar service.
   * @param controller The command controller.
   * @return The number of events successfully imported.
   * @throws IOException If an I/O error occurs.
   */
  public static int importFromCSV(File file, CalendarService service,
                                  GUIControllerListener controller)
          throws IOException {
    int importedCount = 0;
    int errorCount = 0;

    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
      String headerLine = reader.readLine();
      if (headerLine == null) {
        throw new IOException("Empty CSV file");
      }

      String[] headers = headerLine.split(",");
      boolean hasSubject = false;
      boolean hasStartDate = false;

      for (String header : headers) {
        if (header.equalsIgnoreCase("Subject")) {
          hasSubject = true;
        }
        if (header.equalsIgnoreCase("Start Date")) {
          hasStartDate = true;
        }
      }

      if (!hasSubject || !hasStartDate) {
        throw new IOException("Invalid CSV format: Missing required columns (Subject, "
                + "Start Date)");
      }

      String line;
      while ((line = reader.readLine()) != null) {
        try {
          String[] values = parseCSVLine(line);
          String command = buildCommandFromCSV(values, headers);

          if (command != null && !command.isEmpty()) {
            boolean success = controller.processCommand(command);
            if (success) {
              importedCount++;
            } else {
              errorCount++;
            }
          }
        } catch (Exception e) {
          errorCount++;
        }
      }
    }

    if (errorCount > 0) {
      throw new IOException("Imported " + importedCount + " events, but " + errorCount
              + " events failed to import.");
    }

    return importedCount;
  }

  /**
   * Parses a CSV line, handling quoted values correctly.
   *
   * @param line The CSV line to parse.
   * @return Array of values from the line.
   */
  protected static String[] parseCSVLine(String line) {
    List<String> values = new ArrayList<>();
    boolean inQuotes = false;
    StringBuilder currentValue = new StringBuilder();

    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);

      if (c == '"') {
        inQuotes = !inQuotes;
      } else if (c == ',' && !inQuotes) {
        values.add(currentValue.toString());
        currentValue = new StringBuilder();
      } else {
        currentValue.append(c);
      }
    }

    values.add(currentValue.toString());
    return values.toArray(new String[0]);
  }

  /**
   * Builds a command to create an event from CSV values.
   *
   * @param values  The values from a CSV line.
   * @param headers The headers from the CSV file.
   * @return A command string to create the event.
   */
  protected static String buildCommandFromCSV(String[] values, String[] headers) {
    if (values.length < headers.length) {
      return null;
    }

    StringBuilder command = new StringBuilder("create event");

    String subject = null;
    String startDate = null;
    String startTime = null;
    String endDate = null;
    String endTime = null;
    String allDay = null;
    String description = null;
    String location = null;

    for (int i = 0; i < headers.length; i++) {
      String header = headers[i].trim();
      String value = values[i].trim();

      if (value.isEmpty()) {
        continue;
      }

      if (header.equalsIgnoreCase("Subject")) {
        subject = value;
      } else if (header.equalsIgnoreCase("Start Date")) {
        startDate = value;
      } else if (header.equalsIgnoreCase("Start Time")) {
        startTime = value;
      } else if (header.equalsIgnoreCase("End Date")) {
        endDate = value;
      } else if (header.equalsIgnoreCase("End Time")) {
        endTime = value;
      } else if (header.equalsIgnoreCase("All Day Event")) {
        allDay = value;
      } else if (header.equalsIgnoreCase("Description")) {
        description = value;
      } else if (header.equalsIgnoreCase("Location")) {
        location = value;
      }
    }

    if (subject == null || startDate == null) {
      return null;
    }

    command.append(" \"").append(subject).append("\"");

    boolean isAllDay = "TRUE".equalsIgnoreCase(allDay) || (startTime == null
            || startTime.isEmpty());

    if (isAllDay) {
      command.append(" on ").append(startDate);
    } else {
      LocalDateTime startDateTime = parseDateTime(startDate, startTime);
      LocalDateTime endDateTime;

      if (endDate != null && endTime != null) {
        endDateTime = parseDateTime(endDate, endTime);
      } else {
        endDateTime = startDateTime.plusHours(1);
      }

      DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
      command.append(" from ").append(startDateTime.format(dtf))
              .append(" to ").append(endDateTime.format(dtf));
    }

    if (location != null && !location.isEmpty()) {
      command.append(" with location \"").append(location).append("\"");
    }

    if (description != null && !description.isEmpty()) {
      command.append(" with description \"").append(description).append("\"");
    }

    return command.toString();
  }

  /**
   * Parses date and time strings into a LocalDateTime.
   *
   * @param dateStr The date string.
   * @param timeStr The time string.
   * @return The parsed LocalDateTime.
   */
  protected static LocalDateTime parseDateTime(String dateStr, String timeStr) {
    try {
      LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);

      if (timeStr == null || timeStr.isEmpty()) {
        return date.atStartOfDay();
      }

      LocalTime time = LocalTime.parse(timeStr, TIME_FORMATTER);
      return LocalDateTime.of(date, time);
    } catch (DateTimeParseException e) {
      try {
        String[] dateParts = dateStr.split("/");
        if (dateParts.length == 3) {
          int month = Integer.parseInt(dateParts[0]);
          int day = Integer.parseInt(dateParts[1]);
          int year = Integer.parseInt(dateParts[2]);
          LocalDate date = LocalDate.of(year, month, day);

          if (timeStr == null || timeStr.isEmpty()) {
            return date.atStartOfDay();
          }

          try {
            LocalTime time = LocalTime.parse(timeStr, TIME_FORMATTER);
            return LocalDateTime.of(date, time);
          } catch (DateTimeParseException e2) {
            DateTimeFormatter altTimeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime time = LocalTime.parse(timeStr, altTimeFormatter);
            return LocalDateTime.of(date, time);
          }
        }
      } catch (Exception ex) {
        //
      }

      throw e;
    }
  }
}