package model;

import java.time.LocalDate;
import java.time.temporal.Temporal;
import java.util.List;

/**
 * Defines the contract for a calendar that manages events.
 * Updated to use Temporal interface for more flexible date/time handling.
 */
public interface ICalendar {

  /**
   * Adds an event to the calendar.
   *
   * @param event The event to be added.
   */
  void addEvent(IEvent event);

  /**
   * Retrieves all events in the calendar.
   *
   * @return A list of all events.
   */
  List<IEvent> getEvents();

  /**
   * Retrieves all events occurring on a specific date.
   *
   * @param date The date for which events should be retrieved.
   * @return A list of events occurring on the given date.
   */
  List<IEvent> getEventsOnDate(LocalDate date);

  /**
   * Checks if a given time range conflicts with any existing events.
   *
   * @param start The start date and time of the range.
   * @param end   The end date and time of the range.
   * @return {@code true} if a conflict exists, otherwise {@code false}.
   */
  boolean hasConflict(Temporal start, Temporal end);

  /**
   * Determines whether the calendar is busy at a specific time.
   *
   * @param time The date and time to check.
   * @return {@code true} if an event is scheduled at that time, otherwise {@code false}.
   */
  boolean isBusy(Temporal time);
}