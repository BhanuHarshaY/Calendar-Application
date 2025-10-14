package controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import model.CalendarService;
import view.CopyEventDialog;
import view.CopyEventsBetweenDatesDialog;
import view.CopyEventsOnDateDialog;
import view.CreateEventDialog;
import view.EditEventsDialog;
import view.SwingView;

/**
 * Interface for GUI controller listeners to handle calendar operations and dialogs.
 */
public interface GUIControllerListener {

  /**
   * Initializes the Swing view with calendar data.
   *
   * @param view The SwingView to initialize.
   */
  void initializeView(SwingView view);

  /**
   * Processes a command string.
   *
   * @param command The command to process.
   * @return True if successful, false otherwise.
   */
  boolean processCommand(String command);

  /**
   * Gets the calendar service instance.
   *
   * @return The CalendarService instance.
   */
  CalendarService getService();

  /**
   * Creates a dialog for creating an event.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CreateEventDialog instance.
   */
  CreateEventDialog createEventDialog(LocalDate selectedDate, String activeCalendar);

  /**
   * Creates a dialog for editing events.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new EditEventsDialog instance.
   */
  EditEventsDialog editEventsDialog(LocalDate selectedDate, String activeCalendar);

  /**
   * Creates a dialog for copying a single event.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CopyEventDialog instance.
   */
  CopyEventDialog copyEventDialog(LocalDate selectedDate, String activeCalendar);

  /**
   * Creates a dialog for copying events on a specific date.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CopyEventsOnDateDialog instance.
   */
  CopyEventsOnDateDialog copyEventsOnDateDialog(LocalDate selectedDate, String activeCalendar);

  /**
   * Creates a dialog for copying events between dates.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CopyEventsBetweenDatesDialog instance.
   */
  CopyEventsBetweenDatesDialog copyEventsBetweenDatesDialog(LocalDate selectedDate,
                                                            String activeCalendar);

  /**
   * Checks if a specific time is busy in the active calendar.
   *
   * @param time The time to check.
   * @return True if busy, false otherwise.
   */
  boolean checkStatus(LocalDateTime time);
}