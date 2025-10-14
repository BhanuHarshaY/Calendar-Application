package view;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import model.IEvent;

/**
 * Defines the contract for the user interface, handling user input and output.
 * Updated to support timezone display and calendar listing.
 */
public interface IView {

  /**
   * Reads a command from the user input.
   *
   * @return The raw command string entered by the user
   */
  String readCommand();

  /**
   * Displays a list of events occurring on a specific date.
   *
   * @param events The list of events to display
   * @param date   The date for which events are shown
   */
  void showEvents(List<IEvent> events, LocalDate date);

  /**
   * Displays a list of events with timezone information.
   *
   * @param events   The list of events to display
   * @param date     The date for which events are shown
   * @param timezone The timezone of the calendar
   */
  void showEvents(List<IEvent> events, LocalDate date, ZoneId timezone);

  /**
   * Displays an error message to the user.
   *
   * @param message The error message to display
   */
  void showError(String message);

  /**
   * Displays an informational message to the user.
   *
   * @param message The info message to display
   */
  void showInfo(String message);

  /**
   * Displays information about all available calendars.
   *
   * @param calendarNames  The names of all available calendars
   * @param activeCalendar The name of the active calendar (or null if none)
   */
  void showCalendars(Set<String> calendarNames, String activeCalendar);
}