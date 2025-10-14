package controller;

import java.util.Set;

import model.CalendarService;
import view.IView;

/**
 * Command handler for listing all available calendars.
 * Handles the "list calendars" command.
 */
public class ListCalendarsCommand extends AbstractCommand {

  /**
   * Constructs a ListCalendarsCommand with the specified parameters.
   *
   * @param rawCommand The raw command string.
   * @param service    The calendar service.
   * @param view       The user interface.
   */
  public ListCalendarsCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the list calendars command.
   * Displays all available calendars and marks the active one.
   *
   * @return Always returns true as this is an informational command.
   */
  @Override
  public boolean execute() {
    Set<String> calendarNames = service.getCalendarManager().getAllCalendarNames();
    String activeCalendar = null;

    try {
      activeCalendar = service.getCalendarManager().getActiveCalendarName();
    } catch (IllegalStateException e) {
      //
    }

    view.showCalendars(calendarNames, activeCalendar);
    return true;
  }
}