package view;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import model.IEvent;

/**
 * Console implementation of the IView interface for user interaction.
 * Updated to display timezone information.
 */
public class ConsoleView implements IView {
  private final Scanner scanner = new Scanner(System.in);

  /**
   * Reads a command from the console input.
   *
   * @return The command string entered by the user
   */
  @Override
  public String readCommand() {
    System.out.print("> ");
    String input = scanner.nextLine();
    input = input.replaceFirst("^>+ *", "");
    input = input.strip();
    return input;
  }

  /**
   * Displays events for a specific date to the console.
   *
   * @param events List of events to display
   * @param date   The date for which events are being shown
   */
  @Override
  public void showEvents(List<IEvent> events, LocalDate date) {
    if (events.isEmpty()) {
      System.out.println("No events on " + date);
    } else {
      System.out.println("Events on " + date + ":");
      for (IEvent event : events) {
        StringBuilder sb = new StringBuilder();
        sb.append("- ").append(event.getSubject())
                .append(" (").append(event.getStartDateTime())
                .append(" to ").append(event.getEndDateTime()).append(")");

        // Add location if available
        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
          sb.append(", Location: ").append(event.getLocation());
        }

        // Add description if available
        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
          sb.append(", Description: ").append(event.getDescription());
        }

        System.out.println(sb);
      }
    }
  }

  /**
   * Displays events for a specific date to the console.
   * Includes timezone information.
   *
   * @param events   List of events to display
   * @param date     The date for which events are being shown
   * @param timezone The timezone of the calendar
   */
  public void showEvents(List<IEvent> events, LocalDate date, ZoneId timezone) {
    if (events.isEmpty()) {
      System.out.println("No events on " + date + " (" + timezone + ")");
    } else {
      System.out.println("Events on " + date + " (" + timezone + "):");
      for (IEvent event : events) {
        StringBuilder sb = new StringBuilder();
        sb.append("- ").append(event.getSubject())
                .append(" (").append(event.getStartDateTime())
                .append(" to ").append(event.getEndDateTime())
                .append(" ").append(timezone).append(")");

        // Add location if available
        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
          sb.append(", Location: ").append(event.getLocation());
        }

        // Add description if available
        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
          sb.append(", Description: ").append(event.getDescription());
        }

        System.out.println(sb);
      }
    }
  }

  /**
   * Displays an error message to the console.
   *
   * @param message The error message to display
   */
  @Override
  public void showError(String message) {
    System.err.println("ERROR: " + message);
  }

  /**
   * Displays an informational message to the console.
   *
   * @param message The information message to display
   */
  @Override
  public void showInfo(String message) {
    System.out.println(message);
  }

  /**
   * Displays information about all available calendars.
   *
   * @param calendarNames  The names of all available calendars
   * @param activeCalendar The name of the active calendar (or null if none)
   */
  public void showCalendars(Set<String> calendarNames, String activeCalendar) {
    System.out.println("Available Calendars:");
    for (String name : calendarNames) {
      if (name.equals(activeCalendar)) {
        System.out.println("* " + name + " (active)");
      } else {
        System.out.println("  " + name);
      }
    }
  }
}