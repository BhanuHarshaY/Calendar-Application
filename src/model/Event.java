package model;

import java.time.LocalDateTime;
import java.time.temporal.Temporal;

/**
 * Implementation of the IEvent interface representing a calendar event.
 * Uses the Temporal interface for more flexible date/time handling.
 */
public class Event implements IEvent {
  private String subject;
  private Temporal start;
  private Temporal end;
  private String location;
  private String description;
  private boolean allDay;
  private String recurrenceGroupId;

  /**
   * Constructs a new Event with the specified details.
   *
   * @param subject     The event subject/title
   * @param start       The start date and time
   * @param end         The end date and time
   * @param location    The event location
   * @param description The event description
   * @param allDay      Whether the event is an all-day event
   */
  public Event(String subject, Temporal start, Temporal end, String location,
               String description, boolean allDay) {
    this.subject = subject;
    this.start = start;
    this.end = end;
    this.location = location;
    this.description = description;
    this.allDay = allDay;
    this.recurrenceGroupId = "";
  }

  /**
   * Gets the subject/title of the event.
   *
   * @return The event subject
   */
  @Override
  public String getSubject() {
    return subject;
  }

  /**
   * Sets the subject/title of the event.
   *
   * @param subject The new subject
   */
  @Override
  public void setSubject(String subject) {
    this.subject = subject;
  }

  /**
   * Gets the start date and time of the event.
   *
   * @return The start datetime as LocalDateTime
   */
  @Override
  public LocalDateTime getStartDateTime() {
    return (LocalDateTime) start;
  }

  /**
   * Gets the end date and time of the event.
   *
   * @return The end datetime as LocalDateTime
   */
  @Override
  public LocalDateTime getEnd() {
    return (LocalDateTime) end;
  }

  /**
   * Sets the end date and time of the event.
   *
   * @param end The new end datetime
   */
  @Override
  public void setEnd(Temporal end) {
    this.end = end;
  }

  /**
   * Gets the location of the event.
   *
   * @return The event location
   */
  @Override
  public String getLocation() {
    return location;
  }

  /**
   * Sets the location of the event.
   *
   * @param location The new location
   */
  @Override
  public void setLocation(String location) {
    this.location = location;
  }

  /**
   * Gets the description of the event.
   *
   * @return The event description
   */
  @Override
  public String getDescription() {
    return description;
  }

  /**
   * Sets the description of the event.
   *
   * @param description The new description
   */
  @Override
  public void setDescription(String description) {
    this.description = description;
  }

  /**
   * Checks if the event is an all-day event.
   *
   * @return True if all-day, false otherwise
   */
  @Override
  public boolean isAllDay() {
    return allDay;
  }

  /**
   * Sets whether the event is an all-day event.
   *
   * @param allDay True if all-day, false otherwise
   */
  @Override
  public void setAllDay(boolean allDay) {
    this.allDay = allDay;
  }

  /**
   * Gets the start date and time of the event.
   *
   * @return The start datetime as Temporal
   */
  @Override
  public Temporal getStart() {
    return start;
  }

  /**
   * Sets the start date and time of the event.
   *
   * @param start The new start datetime
   */
  @Override
  public void setStart(Temporal start) {
    this.start = start;
  }

  /**
   * Checks if this event conflicts with a given time range.
   *
   * @param otherStart The start of the other time range
   * @param otherEnd   The end of the other time range
   * @return True if there is a conflict, false otherwise
   */
  @Override
  public boolean conflictsWith(Temporal otherStart, Temporal otherEnd) {
    LocalDateTime thisStart = (LocalDateTime) this.start;
    LocalDateTime thisEnd = (LocalDateTime) this.end;
    LocalDateTime otherStartLDT = (LocalDateTime) otherStart;
    LocalDateTime otherEndLDT = (LocalDateTime) otherEnd;

    return thisStart.isBefore(otherEndLDT) && thisEnd.isAfter(otherStartLDT);
  }

  /**
   * Gets the end date and time of the event.
   *
   * @return The end datetime as Temporal
   */
  @Override
  public Temporal getEndDateTime() {
    return end;
  }

  /**
   * Gets the recurrence group ID of the event.
   *
   * @return The recurrence group ID
   */
  @Override
  public String getRecurrenceGroupId() {
    return recurrenceGroupId;
  }

  /**
   * Sets the recurrence group ID of the event.
   *
   * @param recurrenceGroupId The new recurrence group ID
   */
  @Override
  public void setRecurrenceGroupId(String recurrenceGroupId) {
    this.recurrenceGroupId = recurrenceGroupId;
  }
}