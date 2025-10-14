package model;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manages multiple calendars in the application.
 * Provides methods to create, retrieve, and modify calendars.
 */
public abstract class CalendarManager {
  private final Map<String, Calendar> calendars;
  private final Map<String, ZoneId> calendarTimezones;
  private String activeCalendarName;

  /**
   * Constructs a new calendar manager with no calendars.
   */
  public CalendarManager() {
    this.calendars = new HashMap<>();
    this.calendarTimezones = new HashMap<>();
    this.activeCalendarName = null;
  }

  /**
   * Creates a new calendar with the specified name and timezone.
   *
   * @param name     The unique name for the calendar
   * @param timezone The timezone for the calendar in IANA format (e.g., "America/New_York")
   * @return true if calendar was created successfully, false if name already exists
   * @throws IllegalArgumentException if the timezone is invalid
   */
  public boolean createCalendar(String name, String timezone) {
    if (calendars.containsKey(name)) {
      return false;
    }

    try {
      ZoneId zoneId = ZoneId.of(timezone);
      Calendar calendar = new Calendar();
      calendars.put(name, calendar);
      calendarTimezones.put(name, zoneId);

      if (activeCalendarName == null) {
        activeCalendarName = name;
      }

      return true;
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid timezone: " + timezone);
    }
  }

  /**
   * Gets the calendar with the specified name.
   *
   * @param name The name of the calendar to retrieve
   * @return The calendar, or null if not found
   */
  public Calendar getCalendar(String name) {
    return calendars.get(name);
  }

  /**
   * Gets the active calendar.
   *
   * @return The currently active calendar, or null if none is active
   * @throws IllegalStateException if no calendar is currently active
   */
  public Calendar getActiveCalendar() {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar selected");
    }
    return calendars.get(activeCalendarName);
  }

  /**
   * Sets the active calendar by name.
   *
   * @param name The name of the calendar to set as active
   * @return true if the calendar was found and set as active, false otherwise
   */
  public boolean setActiveCalendar(String name) {
    if (calendars.containsKey(name)) {
      activeCalendarName = name;
      return true;
    }
    return false;
  }

  /**
   * Gets the name of the currently active calendar.
   *
   * @return The active calendar name, or null if none is active
   */
  public String getActiveCalendarName() {
    return activeCalendarName;
  }

  /**
   * Gets the timezone of the specified calendar.
   *
   * @param calendarName The name of the calendar
   * @return The timezone of the calendar
   * @throws IllegalArgumentException if the calendar doesn't exist
   */
  public ZoneId getCalendarTimezone(String calendarName) {
    if (!calendarTimezones.containsKey(calendarName)) {
      throw new IllegalArgumentException("Calendar not found: " + calendarName);
    }
    return calendarTimezones.get(calendarName);
  }

  /**
   * Gets the timezone of the active calendar.
   *
   * @return The timezone of the active calendar
   * @throws IllegalStateException if no calendar is active
   */
  public ZoneId getActiveCalendarTimezone() {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar selected");
    }
    return calendarTimezones.get(activeCalendarName);
  }

  /**
   * Changes the name of a calendar.
   *
   * @param oldName The current name of the calendar
   * @param newName The new name for the calendar
   * @return true if the name was changed successfully, false otherwise
   */
  public boolean renameCalendar(String oldName, String newName) {
    if (!calendars.containsKey(oldName) || calendars.containsKey(newName)) {
      return false;
    }

    Calendar calendar = calendars.remove(oldName);
    ZoneId timezone = calendarTimezones.remove(oldName);

    calendars.put(newName, calendar);
    calendarTimezones.put(newName, timezone);

    if (activeCalendarName != null && activeCalendarName.equals(oldName)) {
      activeCalendarName = newName;
    }

    return true;
  }

  /**
   * Changes the timezone of a calendar.
   *
   * @param calendarName The name of the calendar
   * @param timezone     The new timezone in IANA format
   * @return true if the timezone was changed successfully
   * @throws IllegalArgumentException if the calendar doesn't exist or the timezone is invalid
   */
  public boolean changeCalendarTimezone(String calendarName, String timezone) {
    if (!calendars.containsKey(calendarName)) {
      throw new IllegalArgumentException("Calendar not found: " + calendarName);
    }

    try {
      ZoneId zoneId = ZoneId.of(timezone);
      calendarTimezones.put(calendarName, zoneId);
      return true;
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid timezone: " + timezone);
    }
  }

  /**
   * Gets all calendar names in the system.
   *
   * @return A set of all calendar names
   */
  public Set<String> getAllCalendarNames() {
    return calendars.keySet();
  }

  /**
   * Checks if a calendar with the given name exists.
   *
   * @param name The calendar name to check
   * @return true if the calendar exists, false otherwise
   */
  public boolean calendarExists(String name) {
    return calendars.containsKey(name);
  }

  /**
   * Abstract method to check if any calendar exists.
   *
   * @return True if any calendar exists, false otherwise.
   */
  public abstract boolean calendarExists();
}