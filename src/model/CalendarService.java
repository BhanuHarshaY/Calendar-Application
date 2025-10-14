package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing calendar operations.
 * Updated to support multiple calendars and timezone functionality.
 */
public class CalendarService {
  private final CalendarManager calendarManager;

  /**
   * Constructs a CalendarService with the specified calendar manager.
   *
   * @param calendarManager The calendar manager to use.
   */
  public CalendarService(CalendarManager calendarManager) {
    this.calendarManager = calendarManager;
  }

  /**
   * Checks if any calendar exists.
   *
   * @return True if a calendar exists, false otherwise
   */
  public boolean calendarExists() {
    return calendarManager.getActiveCalendarName() != null;
  }

  /**
   * Gets the calendar manager used by this service.
   *
   * @return The calendar manager
   */
  public CalendarManager getCalendarManager() {
    return calendarManager;
  }

  /**
   * Gets the active calendar.
   *
   * @return The active calendar
   * @throws IllegalStateException If no calendar is active
   */
  public Calendar getCalendar() {
    return calendarManager.getActiveCalendar();
  }

  /**
   * Creates a single event with the specified details.
   * Conflicts are always declined.
   *
   * @param subject     The event subject
   * @param start       The event start time
   * @param end         The event end time
   * @param autoDecline Whether to auto-decline if there's a conflict (ignored, always true now)
   * @param location    The event location
   * @param description The event description
   * @param allDay      Whether the event is all-day
   * @return True if the event was created successfully, false otherwise
   */
  public boolean createSingleEvent(String subject, Temporal start, Temporal end,
                                   boolean autoDecline, String location, String description,
                                   boolean allDay) {
    if (calendarManager.getActiveCalendar().hasConflict(start, end)) {
      return false;
    }

    Event newEvent = new Event(subject, start, end, location, description, allDay);
    calendarManager.getActiveCalendar().addEvent(newEvent);
    return true;
  }

  /**
   * Creates an all-day event on the specified date.
   * Conflicts are always declined.
   *
   * @param subject     The event subject
   * @param date        The event date
   * @param autoDecline Whether to auto-decline if there's a conflict (ignored, always true now)
   * @param location    The event location
   * @param description The event description
   * @param allDay      Whether the event is all-day
   * @return True if the event was created successfully, false otherwise
   */
  public boolean createAllDayEvent(String subject, LocalDate date, boolean autoDecline,
                                   String location, String description, boolean allDay) {
    LocalDateTime start = date.atStartOfDay();
    LocalDateTime end = start.plusDays(1);
    return createSingleEvent(subject, start, end, true, location, description,
            true);
  }

  /**
   * Creates a new calendar with the specified name and timezone.
   *
   * @param name     The calendar name
   * @param timezone The timezone in IANA format
   * @return True if the calendar was created successfully, false otherwise
   */
  public boolean createCalendar(String name, String timezone) {
    return calendarManager.createCalendar(name, timezone);
  }

  /**
   * Sets the active calendar.
   *
   * @param name The name of the calendar to set as active
   * @return True if the calendar was set as active, false if not found
   */
  public boolean useCalendar(String name) {
    return calendarManager.setActiveCalendar(name);
  }

  /**
   * Edits a calendar property.
   * When changing timezone, converts all existing events to the new timezone.
   *
   * @param calendarName The name of the calendar to edit
   * @param property     The property to edit (name or timezone)
   * @param newValue     The new value for the property
   * @return True if the edit was successful, false otherwise
   */
  public boolean editCalendar(String calendarName, String property, String newValue) {
    if (!calendarManager.calendarExists(calendarName)) {
      return false;
    }
    switch (property.toLowerCase()) {
      case "name":
        return calendarManager.renameCalendar(calendarName, newValue);
      case "timezone":
        try {
          ZoneId oldTimezone = calendarManager.getCalendarTimezone(calendarName);
          ZoneId newTimezone = ZoneId.of(newValue);
          Calendar calendar = calendarManager.getCalendar(calendarName);
          List<IEvent> events = new ArrayList<>(calendar.getEvents());
          boolean success = calendarManager.changeCalendarTimezone(calendarName, newValue);
          if (!success) {
            return false;
          }
          calendar.getEvents().clear();
          for (IEvent event : events) {
            LocalDateTime oldStart = (LocalDateTime) event.getStart();
            LocalDateTime oldEnd = (LocalDateTime) event.getEndDateTime();
            ZonedDateTime oldStartZoned = oldStart.atZone(oldTimezone);
            ZonedDateTime oldEndZoned = oldEnd.atZone(oldTimezone);
            ZonedDateTime newStartZoned = oldStartZoned.withZoneSameInstant(newTimezone);
            ZonedDateTime newEndZoned = oldEndZoned.withZoneSameInstant(newTimezone);
            Event newEvent = new Event(
                    event.getSubject(),
                    newStartZoned.toLocalDateTime(),
                    newEndZoned.toLocalDateTime(),
                    event.getLocation(),
                    event.getDescription(),
                    event.isAllDay()
            );
            calendar.addEvent(newEvent);
          }
          return true;
        } catch (Exception e) {
          return false;
        }
      default:
        return false;
    }
  }

  /**
   * Copies an event from the active calendar to a target calendar.
   *
   * @param eventName          The name of the event to copy
   * @param startTime          The start time of the event to copy
   * @param targetCalendarName The name of the target calendar
   * @param targetStartTime    The new start time for the copied event
   * @return True if the copy was successful, false otherwise
   */
  public boolean copyEvent(String eventName, Temporal startTime, String targetCalendarName,
                           Temporal targetStartTime) {
    if (!calendarManager.calendarExists(targetCalendarName)) {
      return false;
    }

    IEvent sourceEvent = null;
    for (IEvent event : calendarManager.getActiveCalendar().getEvents()) {
      if (event.getSubject().equals(eventName)) {
        LocalDateTime eventStart = (LocalDateTime) event.getStart();
        LocalDate eventDate = eventStart.toLocalDate();
        LocalDate startDate = ((LocalDateTime) startTime).toLocalDate();

        if (eventDate.equals(startDate)) {
          sourceEvent = event;
          break;
        }
      }
    }

    if (sourceEvent == null) {
      return false;
    }

    ZoneId sourceZone = calendarManager.getActiveCalendarTimezone();
    ZoneId targetZone = calendarManager.getCalendarTimezone(targetCalendarName);

    LocalDateTime sourceStart = (LocalDateTime) sourceEvent.getStart();
    LocalDateTime sourceEnd = (LocalDateTime) sourceEvent.getEndDateTime();
    long durationNanos = java.time.Duration.between(sourceStart, sourceEnd).toNanos();

    LocalDateTime targetStart = (LocalDateTime) targetStartTime;

    LocalDateTime targetEnd = targetStart.plus(java.time.Duration.ofNanos(durationNanos));

    Calendar targetCalendar = calendarManager.getCalendar(targetCalendarName);

    if (targetCalendar.hasConflict(targetStart, targetEnd)) {
      return false;
    }

    Event newEvent = new Event(
            sourceEvent.getSubject(),
            targetStart,
            targetEnd,
            sourceEvent.getLocation(),
            sourceEvent.getDescription(),
            sourceEvent.isAllDay()
    );

    targetCalendar.addEvent(newEvent);
    return true;
  }

  /**
   * Copies all events on a specific date from the active calendar to a target calendar.
   * Properly handles timezone conversion while preserving the date mapping.
   *
   * @param sourceDate         The date from which to copy events
   * @param targetCalendarName The name of the target calendar
   * @param targetDate         The target date for the copied events
   * @return The number of events successfully copied
   */
  public int copyEventsOnDate(LocalDate sourceDate, String targetCalendarName,
                              LocalDate targetDate) {
    if (!calendarManager.calendarExists(targetCalendarName)) {
      return 0;
    }

    List<IEvent> eventsOnDate = calendarManager.getActiveCalendar().getEventsOnDate(sourceDate);
    if (eventsOnDate.isEmpty()) {
      return 0;
    }

    int copyCount = 0;
    Calendar targetCalendar = calendarManager.getCalendar(targetCalendarName);
    ZoneId sourceZone = calendarManager.getActiveCalendarTimezone();
    ZoneId targetZone = calendarManager.getCalendarTimezone(targetCalendarName);

    for (IEvent sourceEvent : eventsOnDate) {
      LocalDateTime sourceStart = (LocalDateTime) sourceEvent.getStart();
      LocalDateTime sourceEnd = (LocalDateTime) sourceEvent.getEndDateTime();

      ZonedDateTime sourceStartZoned = sourceStart.atZone(sourceZone);
      ZonedDateTime sourceEndZoned = sourceEnd.atZone(sourceZone);
      ZonedDateTime targetStartZoned = sourceStartZoned.withZoneSameInstant(targetZone);
      ZonedDateTime targetEndZoned = sourceEndZoned.withZoneSameInstant(targetZone);

      LocalDateTime targetStart = targetStartZoned.toLocalDateTime();
      LocalDateTime targetEnd = targetEndZoned.toLocalDateTime();

      if (targetCalendar.hasConflict(targetStart, targetEnd)) {
        continue;
      }

      Event newEvent = new Event(
              sourceEvent.getSubject(),
              targetStart,
              targetEnd,
              sourceEvent.getLocation(),
              sourceEvent.getDescription(),
              sourceEvent.isAllDay()
      );
      targetCalendar.addEvent(newEvent);
      copyCount++;
    }

    return copyCount;
  }

  /**
   * Copies events within a date range from the active calendar to a target calendar.
   * All events in the date range are copied to the target calendar, with times properly
   * converted between timezones, preserving the exact moment in time.
   *
   * @param startDate          The start date of the range (inclusive)
   * @param endDate            The end date of the range (inclusive)
   * @param targetCalendarName The name of the target calendar
   * @param targetStartDate    The target start date for the copied events
   * @return The number of events successfully copied
   */
  public int copyEventsBetweenDates(LocalDate startDate, LocalDate endDate,
                                    String targetCalendarName, LocalDate targetStartDate) {
    if (!calendarManager.calendarExists(targetCalendarName)) {
      return 0;
    }

    List<IEvent> eventsInRange = calendarManager.getActiveCalendar()
            .getEventsBetweenDates(startDate, endDate);
    if (eventsInRange.isEmpty()) {
      return 0;
    }

    int copyCount = 0;
    Calendar targetCalendar = calendarManager.getCalendar(targetCalendarName);
    ZoneId sourceZone = calendarManager.getActiveCalendarTimezone();
    ZoneId targetZone = calendarManager.getCalendarTimezone(targetCalendarName);

    for (IEvent sourceEvent : eventsInRange) {
      LocalDateTime sourceStart = (LocalDateTime) sourceEvent.getStart();
      LocalDateTime sourceEnd = (LocalDateTime) sourceEvent.getEndDateTime();

      ZonedDateTime sourceStartZoned = sourceStart.atZone(sourceZone);
      ZonedDateTime sourceEndZoned = sourceEnd.atZone(sourceZone);
      ZonedDateTime targetStartZoned = sourceStartZoned.withZoneSameInstant(targetZone);
      ZonedDateTime targetEndZoned = sourceEndZoned.withZoneSameInstant(targetZone);

      LocalDateTime targetStart = targetStartZoned.toLocalDateTime();
      LocalDateTime targetEnd = targetEndZoned.toLocalDateTime();

      if (targetCalendar.hasConflict(targetStart, targetEnd)) {
        continue;
      }

      Event newEvent = new Event(
              sourceEvent.getSubject(),
              targetStart,
              targetEnd,
              sourceEvent.getLocation(),
              sourceEvent.getDescription(),
              sourceEvent.isAllDay()
      );
      targetCalendar.addEvent(newEvent);
      copyCount++;
    }

    return copyCount;
  }
}