package controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import model.CalendarService;
import model.IEvent;
import view.IView;

/**
 * Command handler for editing calendar events.
 * Updated to support editing events and handling conflicts according to new requirements.
 */
public class EditEventCommand extends AbstractCommand {
  private static final DateTimeFormatter DATE_TIME_FORMATTER =
          DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Constructs an EditEventCommand with the specified command string and dependencies.
   *
   * @param rawCommand The raw command string to process
   * @param service    CalendarService for business logic
   * @param view       IView for user interaction
   */
  public EditEventCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the event editing command by parsing parameters and updating events.
   * Updated to handle conflicts according to new requirements.
   *
   * @return true if event editing was successful, false otherwise
   */
  @Override
  public boolean execute() {
    List<String> parts = CommandParser.parseCommand(rawCommand);
    if (parts.size() < 5 || !parts.get(0).equalsIgnoreCase("edit")) {
      CommandParser.haltWithError(rawCommand, "Invalid edit events command format. "
              + "Expected:\n"
              + "1. edit event <property> <eventName> from <dateTimeString> to <dateTime"
              + "String> with <newValue>\n"
              + "2. edit events <property> <eventName> from <dateTimeString> with <newValue>\n"
              + "3. edit events <property> <eventName> <newValue>", view);
      return false;
    }

    if (parts.get(1).equalsIgnoreCase("event")) {
      return handleSingleEventRangeEdit(parts);
    } else if (parts.get(1).equalsIgnoreCase("events")) {
      boolean hasFrom = parts.contains("from");
      if (hasFrom) {
        return handleMultipleEventsFromEdit(parts);
      } else {
        return handleAllEventsEdit(parts);
      }
    } else {
      CommandParser.haltWithError(rawCommand, "Invalid edit events command format.", view);
      return false;
    }
  }

  private boolean handleSingleEventRangeEdit(List<String> parts) {
    if (parts.size() < 9) {
      CommandParser.haltWithError(rawCommand, "Invalid format for edit event. "
              + "Expected: edit event <property> <eventName> from <dateTimeString> "
              + "to <dateTimeString> with <newValue>", view);
      return false;
    }

    String property = parts.get(2).toLowerCase();

    StringBuilder eventNameBuilder = new StringBuilder();
    int index = 3;
    while (index < parts.size() && !parts.get(index).equalsIgnoreCase("from")) {
      if (eventNameBuilder.length() > 0) {
        eventNameBuilder.append(" ");
      }
      eventNameBuilder.append(parts.get(index));
      index++;
    }
    String eventName = eventNameBuilder.toString().replaceAll("^\"|\"$", "");
    if (eventName.isEmpty()) {
      CommandParser.haltWithError(rawCommand, "Event name cannot be empty", view);
      return false;
    }

    if (index >= parts.size() || !parts.get(index).equalsIgnoreCase("from")) {
      CommandParser.haltWithError(rawCommand, "Missing 'from' keyword", view);
      return false;
    }
    index++;
    String startTimeStr = parts.get(index++);

    if (index >= parts.size() || !parts.get(index).equalsIgnoreCase("to")) {
      CommandParser.haltWithError(rawCommand, "Missing 'to' keyword", view);
      return false;
    }
    index++;
    String endTimeStr = parts.get(index++);

    if (index >= parts.size() || !parts.get(index).equalsIgnoreCase("with")) {
      CommandParser.haltWithError(rawCommand, "Missing 'with' keyword", view);
      return false;
    }
    index++;
    StringBuilder newValueBuilder = new StringBuilder();
    while (index < parts.size()) {
      if (newValueBuilder.length() > 0) {
        newValueBuilder.append(" ");
      }
      newValueBuilder.append(parts.get(index));
      index++;
    }
    String newValue = newValueBuilder.toString().replaceAll("^\"|\"$", "");
    if (newValue.isEmpty()) {
      CommandParser.haltWithError(rawCommand, "New value cannot be empty", view);
      return false;
    }

    LocalDateTime startTime;
    LocalDateTime endTime;
    try {
      startTime = LocalDateTime.parse(startTimeStr, DATE_TIME_FORMATTER);
      endTime = LocalDateTime.parse(endTimeStr, DATE_TIME_FORMATTER);
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Invalid datetime format: "
              + e.getMessage(), view);
      return false;
    }

    LocalDateTime newDateTime = null;
    if (property.equals("start") || property.equals("end")) {
      try {
        newDateTime = LocalDateTime.parse(newValue, DATE_TIME_FORMATTER);
      } catch (DateTimeParseException e) {
        CommandParser.haltWithError(rawCommand, "Invalid new datetime format: "
                + newValue, view);
        return false;
      }
    }

    boolean found = false;
    int updatedCount = 0;
    List<IEvent> events = service.getCalendar().getEvents();

    System.out.println("Checking events for: " + eventName + " from " + startTime + " to "
            + endTime);
    for (IEvent event : events) {
      System.out.println(" - Event: " + event.getSubject() + ", Start: " + event.getStart()
              + ", End: " + event.getEnd());
    }

    for (IEvent event : events) {
      LocalDateTime eventStart = (LocalDateTime) event.getStart();
      LocalDateTime eventEnd = event.getEnd();

      if (event.getSubject().equals(eventName)
              && !eventStart.isBefore(startTime)
              && !eventEnd.isAfter(endTime)) {
        found = true;
        if (property.equals("start") || property.equals("end")) {
          LocalDateTime newStart = property.equals("start") ? newDateTime : eventStart;
          LocalDateTime newEnd = property.equals("end") ? newDateTime : eventEnd;

          if (newEnd.isBefore(newStart) || newEnd.equals(newStart)) {
            CommandParser.haltWithError(rawCommand, "New end time must be after new "
                    + "start time", view);
            return false;
          }

          for (IEvent otherEvent : events) {
            if (otherEvent == event) {
              continue;
            }
            LocalDateTime otherStart = (LocalDateTime) otherEvent.getStart();
            LocalDateTime otherEnd = otherEvent.getEnd();
            if (!(newEnd.isBefore(otherStart) || newStart.isAfter(otherEnd))) {
              CommandParser.haltWithError(rawCommand, "Editing this event "
                      + "would create a conflict with: "
                      + otherEvent.getSubject(), view);
              return false;
            }
          }
        } else if (!property.equals("subject") && !property.equals("location")
                && !property.equals("description") && !property.equals("name")) {
          CommandParser.haltWithError(rawCommand, "Invalid property: " + property, view);
          return false;
        }
      }
    }

    if (!found) {
      CommandParser.haltWithError(rawCommand, "No event found with name '" + eventName
              + "' in the specified time range", view);
      return false;
    }

    for (IEvent event : events) {
      LocalDateTime eventStart = (LocalDateTime) event.getStart();
      LocalDateTime eventEnd = event.getEnd();

      if (event.getSubject().equals(eventName)
              && !eventStart.isBefore(startTime)
              && !eventEnd.isAfter(endTime)) {
        if (updateEventProperty(event, property, property.equals("start") || property
                .equals("end") ? newDateTime : newValue)) {
          updatedCount++;
        }
      }
    }

    if (updatedCount > 0) {
      view.showInfo(updatedCount + " event(s) edited successfully");
      return true;
    }
    return false;
  }

  private boolean handleMultipleEventsFromEdit(List<String> parts) {
    if (parts.size() < 7) {
      CommandParser.haltWithError(rawCommand, "Invalid format for edit events."
              + " Expected: edit events <property> <eventName> from <dateTimeString> "
              + "with <newValue>", view);
      return false;
    }

    String property = parts.get(2).toLowerCase();

    StringBuilder eventNameBuilder = new StringBuilder();
    int index = 3;
    while (index < parts.size() && !parts.get(index).equalsIgnoreCase("from")) {
      if (eventNameBuilder.length() > 0) {
        eventNameBuilder.append(" ");
      }
      eventNameBuilder.append(parts.get(index));
      index++;
    }
    String eventName = eventNameBuilder.toString().replaceAll("^\"|\"$", "");
    if (eventName.isEmpty()) {
      CommandParser.haltWithError(rawCommand, "Event name cannot be empty", view);
      return false;
    }

    if (index >= parts.size() || !parts.get(index).equalsIgnoreCase("from")) {
      CommandParser.haltWithError(rawCommand, "Missing 'from' keyword", view);
      return false;
    }
    index++;
    String fromTimeStr = parts.get(index++);

    if (index >= parts.size() || !parts.get(index).equalsIgnoreCase("with")) {
      CommandParser.haltWithError(rawCommand, "Missing 'with' keyword", view);
      return false;
    }
    index++;
    StringBuilder newValueBuilder = new StringBuilder();
    while (index < parts.size()) {
      if (newValueBuilder.length() > 0) {
        newValueBuilder.append(" ");
      }
      newValueBuilder.append(parts.get(index));
      index++;
    }
    String newValue = newValueBuilder.toString().replaceAll("^\"|\"$", "");
    if (newValue.isEmpty()) {
      CommandParser.haltWithError(rawCommand, "New value cannot be empty", view);
      return false;
    }

    LocalDateTime fromTime;
    try {
      fromTime = LocalDateTime.parse(fromTimeStr, DATE_TIME_FORMATTER);
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Invalid datetime format: "
              + fromTimeStr, view);
      return false;
    }

    LocalDateTime newDateTime = null;
    boolean newAllDay = false;
    if (property.equals("start") || property.equals("allday")) {
      if (property.equals("allday")) {
        newAllDay = Boolean.parseBoolean(newValue);
      } else {
        try {
          newDateTime = LocalDateTime.parse(newValue, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
          CommandParser.haltWithError(rawCommand, "Invalid new datetime format: "
                  + newValue, view);
          return false;
        }
      }
    }

    boolean found = false;
    int updatedCount = 0;
    List<IEvent> events = service.getCalendar().getEvents();

    System.out.println("Checking events for: " + eventName + " from " + fromTime);
    for (IEvent event : events) {
      System.out.println(" - Event: " + event.getSubject() + ", Start: " + event.getStart()
              + ", End: " + event.getEnd());
    }

    for (IEvent event : events) {
      if (event.getSubject().equals(eventName)
              && !((LocalDateTime) event.getStart()).isBefore(fromTime)) {
        found = true;
        if (property.equals("start")) {
          LocalDateTime newStart = newDateTime;
          LocalDateTime newEnd = event.getEnd();

          if (newEnd.isBefore(newStart) || newEnd.equals(newStart)) {
            CommandParser.haltWithError(rawCommand, "New end time must be after "
                    + "new start time", view);
            return false;
          }

          for (IEvent otherEvent : events) {
            if (otherEvent == event) {
              continue;
            }
            LocalDateTime otherStart = (LocalDateTime) otherEvent.getStart();
            LocalDateTime otherEnd = otherEvent.getEnd();
            if (!(newEnd.isBefore(otherStart) || newStart.isAfter(otherEnd))) {
              CommandParser.haltWithError(rawCommand, "Editing this event would create"
                      + " a conflict with: "
                      + otherEvent.getSubject(), view);
              return false;
            }
          }
        }  else if (!property.equals("subject") && !property.equals("location")
                && !property.equals("description") && !property.equals("name")) {
          CommandParser.haltWithError(rawCommand, "Invalid property: " + property, view);
          return false;
        }
      }
    }

    if (!found) {
      CommandParser.haltWithError(rawCommand, "No event found with name '" + eventName
              + "' starting from " + fromTime, view);
      return false;
    }

    for (IEvent event : events) {
      if (event.getSubject().equals(eventName)
              && !((LocalDateTime) event.getStart()).isBefore(fromTime)) {
        if (property.equals("start")) {
          if (updateEventProperty(event, property, newDateTime)) {
            LocalDateTime newStart = newDateTime;
            LocalDateTime newEnd = event.getEnd();
            boolean isAllDay = newStart.toLocalTime().equals(LocalDateTime.MIN.toLocalTime())
                    && newEnd.toLocalTime().equals(LocalDateTime.MAX.toLocalTime()
                            .withNano(0));
            updateEventProperty(event, "allday", isAllDay);
            updatedCount++;
          }
        } else if (property.equals("allday")) {
          if (updateEventProperty(event, property, newAllDay)) {
            if (newAllDay) {
              LocalDate eventDate = ((LocalDateTime) event.getStart()).toLocalDate();
              updateEventProperty(event, "start", eventDate.atStartOfDay());
              updateEventProperty(event, "end", eventDate.atTime(23, 59));
            }
            updatedCount++;
          }
        } else if (updateEventProperty(event, property, newValue)) {
          updatedCount++;
        }
      }
    }

    if (updatedCount > 0) {
      view.showInfo(updatedCount + " event(s) edited successfully");
      return true;
    }
    return false;
  }

  private boolean handleAllEventsEdit(List<String> parts) {
    if (parts.size() < 5) {
      CommandParser.haltWithError(rawCommand, "Invalid format for edit events. Expected:"
              + " edit events <property> <eventName> <newValue>", view);
      return false;
    }

    String property = parts.get(2).toLowerCase();

    StringBuilder eventNameBuilder = new StringBuilder();
    int index = 3;
    int lastIndex = parts.size() - 1;
    while (index < lastIndex) {
      if (eventNameBuilder.length() > 0) {
        eventNameBuilder.append(" ");
      }
      eventNameBuilder.append(parts.get(index));
      index++;
    }
    String eventName = eventNameBuilder.toString().replaceAll("^\"|\"$", "");
    if (eventName.isEmpty()) {
      CommandParser.haltWithError(rawCommand, "Event name cannot be empty", view);
      return false;
    }

    StringBuilder newValueBuilder = new StringBuilder();
    while (index < parts.size()) {
      if (newValueBuilder.length() > 0) {
        newValueBuilder.append(" ");
      }
      newValueBuilder.append(parts.get(index));
      index++;
    }
    String newValue = newValueBuilder.toString().replaceAll("^\"|\"$", "");
    if (newValue.isEmpty()) {
      CommandParser.haltWithError(rawCommand, "New value cannot be empty", view);
      return false;
    }

    LocalDateTime newDateTime = null;
    boolean newAllDay = false;
    if (property.equals("start") || property.equals("end") || property.equals("allday")) {
      if (property.equals("allday")) {
        newAllDay = Boolean.parseBoolean(newValue);
      } else {
        try {
          newDateTime = LocalDateTime.parse(newValue, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
          CommandParser.haltWithError(rawCommand, "Invalid new datetime format: "
                  + newValue, view);
          return false;
        }
      }
    }

    boolean found = false;
    int updatedCount = 0;
    List<IEvent> events = service.getCalendar().getEvents();

    System.out.println("Checking events for: " + eventName);
    for (IEvent event : events) {
      System.out.println(" - Event: " + event.getSubject() + ", Start: " + event.getStart()
              + ", End: " + event.getEnd());
    }

    for (IEvent event : events) {
      if (event.getSubject().equals(eventName)) {
        found = true;
        if (property.equals("start") || property.equals("end")) {
          LocalDateTime newStart = property.equals("start") ? newDateTime : (LocalDateTime) event
                  .getStart();
          LocalDateTime newEnd = property.equals("end") ? newDateTime : event.getEnd();

          if (newEnd.isBefore(newStart) || newEnd.equals(newStart)) {
            CommandParser.haltWithError(rawCommand, "New end time must be after "
                    + "new start time", view);
            return false;
          }

          for (IEvent otherEvent : events) {
            if (otherEvent == event) {
              continue;
            }
            LocalDateTime otherStart = (LocalDateTime) otherEvent.getStart();
            LocalDateTime otherEnd = otherEvent.getEnd();
            if (!(newEnd.isBefore(otherStart) || newStart.isAfter(otherEnd))) {
              CommandParser.haltWithError(rawCommand, "Editing this event would"
                      + " create a conflict with: " + otherEvent.getSubject(), view);
              return false;
            }
          }
        } else if (property.equals("allday")) {
        } else if (!property.equals("subject") && !property.equals("location")
                && !property.equals("description") && !property.equals("name")) {
          CommandParser.haltWithError(rawCommand, "Invalid property: " + property, view);
          return false;
        }
      }
    }

    if (!found) {
      CommandParser.haltWithError(rawCommand, "No events found with name '"
              + eventName + "'", view);
      return false;
    }

    for (IEvent event : events) {
      if (event.getSubject().equals(eventName)) {
        if (property.equals("start") || property.equals("end")) {
          if (updateEventProperty(event, property, newDateTime)) {
            LocalDateTime newStart = property.equals("start") ? newDateTime : (LocalDateTime)
                    event.getStart();
            LocalDateTime newEnd = property.equals("end") ? newDateTime : event.getEnd();
            boolean isAllDay = newStart.toLocalTime().equals(LocalDateTime.MIN.toLocalTime())
                    && newEnd.toLocalTime().equals(LocalDateTime.MAX.toLocalTime()
                    .withNano(0));
            updateEventProperty(event, "allday", isAllDay);
            updatedCount++;
          }
        } else if (property.equals("allday")) {
          if (updateEventProperty(event, property, newAllDay)) {
            if (newAllDay) {
              LocalDate eventDate = ((LocalDateTime) event.getStart()).toLocalDate();
              updateEventProperty(event, "start", eventDate.atStartOfDay());
              updateEventProperty(event, "end", eventDate.atTime(23, 59));
            }
            updatedCount++;
          }
        } else if (updateEventProperty(event, property, newValue)) {
          updatedCount++;
        }
      }
    }

    if (updatedCount > 0) {
      view.showInfo(updatedCount + " event(s) edited successfully");
      return true;
    }
    return false;
  }

  private boolean updateEventProperty(IEvent event, String property, Object newValue) {
    switch (property) {
      case "start":
        event.setStart((LocalDateTime) newValue);
        return true;
      case "end":
        event.setEnd((LocalDateTime) newValue);
        return true;
      case "allday":
        event.setAllDay((Boolean) newValue);
        return true;
      case "location":
        event.setLocation((String) newValue);
        return true;
      case "subject":
      case "name":
        event.setSubject((String) newValue);
        return true;
      case "description":
        event.setDescription((String) newValue);
        return true;
      default:
        return false;
    }
  }
}