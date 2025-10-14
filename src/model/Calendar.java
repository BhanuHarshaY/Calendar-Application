package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of ICalendar interface for managing calendar events.
 * Updated to support timezone awareness.
 */
public class Calendar implements ICalendar {
  private final List<IEvent> events = new ArrayList<>();

  /**
   * Adds an event to the calendar.
   *
   * @param event The event to add
   */
  @Override
  public void addEvent(IEvent event) {
    events.add(event);
  }

  /**
   * Returns all events in the calendar.
   *
   * @return List of all calendar events
   */
  @Override
  public List<IEvent> getEvents() {
    return events;
  }

  /**
   * Returns events occurring on the specified date.
   *
   * @param date The date to check for events
   * @return List of events on the specified date
   */
  @Override
  public List<IEvent> getEventsOnDate(LocalDate date) {
    List<IEvent> eventsOnDate = new ArrayList<>();
    for (IEvent event : events) {
      LocalDateTime eventStart = (LocalDateTime) event.getStart();
      LocalDate eventDate = eventStart.toLocalDate();
      if (eventDate.equals(date)) {
        eventsOnDate.add(event);
      }
    }
    return eventsOnDate;
  }

  /**
   * Checks if the specified time period conflicts with any existing events.
   *
   * @param start Start time of the period to check
   * @param end   End time of the period to check
   * @return true if there is a conflict, false otherwise
   */
  @Override
  public boolean hasConflict(Temporal start, Temporal end) {
    for (IEvent event : events) {
      if (event.conflictsWith(start, end)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Checks if there is an ongoing event at the specified time.
   *
   * @param time The time to check
   * @return true if there is an event in progress, false otherwise
   */
  @Override
  public boolean isBusy(Temporal time) {
    LocalDateTime checkTime = (LocalDateTime) time;
    for (IEvent event : events) {
      LocalDateTime eventStart = (LocalDateTime) event.getStart();
      LocalDateTime eventEnd = (LocalDateTime) event.getEndDateTime();

      if (!checkTime.isBefore(eventStart) && eventEnd.isAfter(checkTime)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns events between the specified date range.
   *
   * @param startDate The start date of the range
   * @param endDate   The end date of the range
   * @return List of events within the date range
   */
  public List<IEvent> getEventsBetweenDates(LocalDate startDate, LocalDate endDate) {
    List<IEvent> eventsInRange = new ArrayList<>();
    for (IEvent event : events) {
      LocalDate eventDate = ((LocalDateTime) event.getStart()).toLocalDate();
      if (!eventDate.isBefore(startDate) && !eventDate.isAfter(endDate)) {
        eventsInRange.add(event);
      }
    }
    return eventsInRange;
  }
}