package model;

import java.time.LocalDateTime;
import java.time.temporal.Temporal;

/**
 * Defines the contract for an event in the calendar.
 * Uses Temporal interface for more flexible date/time handling.
 */
public interface IEvent {

  /**
   * Gets the subject/title of the event.
   *
   * @return The subject of the event.
   */
  String getSubject();


  /**
   * Sets the subject/title of the event.
   *
   * @param subject The new subject of the event.
   */
  void setSubject(String subject);

  /**
   * Gets the start date and time of the event.
   *
   * @return The event's start datetime.
   */
  LocalDateTime getStartDateTime();

  /**
   * Gets the end date and time of the event.
   *
   * @return The event's end datetime.
   */
  Temporal getEndDateTime();

  /**
   * Gets the end date and time of the event.
   *
   * @return The event's end datetime.
   */
  LocalDateTime getEnd();

  /**
   * Sets the end date and time of the event.
   *
   * @param end The new end datetime.
   */
  void setEnd(Temporal end);

  /**
   * Gets the location of the event.
   *
   * @return The event's location.
   */
  String getLocation();

  /**
   * Sets the location of the event.
   *
   * @param location The new location of the event.
   */
  void setLocation(String location);

  /**
   * Gets the description of the event.
   *
   * @return The event's description.
   */
  String getDescription();

  /**
   * Sets the description of the event.
   *
   * @param description The new description of the event.
   */
  void setDescription(String description);

  /**
   * Checks if the event is an all-day event.
   *
   * @return {@code true} if the event is an all-day event, otherwise {@code false}.
   */
  boolean isAllDay();

  /**
   * Sets whether the event is an all-day event.
   *
   * @param allDay {@code true} if the event should be an all-day event, otherwise {@code false}.
   */
  void setAllDay(boolean allDay);

  /**
   * Gets the start date and time of the event.
   *
   * @return The event's start datetime.
   */
  Temporal getStart();


  /**
   * Sets the start date and time of the event.
   *
   * @param start The new start datetime.
   */
  void setStart(Temporal start);

  /**
   * Checks if the event conflicts with another event based on time.
   *
   * @param start The start datetime of the comparison event.
   * @param end   The end datetime of the comparison event.
   * @return {@code true} if there is a conflict, otherwise {@code false}.
   */
  boolean conflictsWith(Temporal start, Temporal end);

  /**
   * Gets the recurrence group ID for a recurring event.
   *
   * @return The identifier for the recurrence group.
   */
  String getRecurrenceGroupId();

  /**
   * Sets the recurrence group ID for a recurring event.
   *
   * @param recurrenceGroupId The identifier for the recurrence group.
   */
  void setRecurrenceGroupId(String recurrenceGroupId);
}