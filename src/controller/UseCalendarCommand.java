package controller;

import java.util.List;

import model.CalendarService;
import view.IView;

/**
 * Command handler for setting the active calendar.
 */
public class UseCalendarCommand implements ICommand {
  private final String rawCommand;
  private final CalendarService service;
  private final IView view;

  /**
   * Constructs a UseCalendarCommand instance.
   *
   * @param rawCommand The raw command string.
   * @param service    The calendar service.
   * @param view       The user interface.
   */
  public UseCalendarCommand(String rawCommand, CalendarService service, IView view) {
    this.rawCommand = rawCommand;
    this.service = service;
    this.view = view;
  }

  /**
   * Executes the command to set the active calendar.
   *
   * @return True if successful, false otherwise.
   */
  @Override
  public boolean execute() {
    List<String> parts = CommandParser.parseCommand(rawCommand);
    if (parts.size() < 4 || !parts.get(0).equalsIgnoreCase("use")
            || !parts.get(1).equalsIgnoreCase("calendar") || !parts.get(2)
            .equals("--name")) {
      CommandParser.haltWithError(rawCommand, "Calendar name must be specified"
              + " with --name", view);
      return false;
    }

    String calendarName = parts.get(3);
    if (calendarName.startsWith("\"") && calendarName.endsWith("\"") && calendarName
            .length() >= 2) {
      calendarName = calendarName.substring(1, calendarName.length() - 1);
    }

    if (!service.getCalendarManager().getAllCalendarNames().contains(calendarName)) {
      CommandParser.haltWithError(rawCommand, "Calendar '" + calendarName
              + "' not found", view);
      return false;
    }

    service.getCalendarManager().setActiveCalendar(calendarName);
    view.showInfo("Now using calendar: " + calendarName);
    return true;
  }
}