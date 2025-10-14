package controller;

import java.util.ArrayList;
import java.util.List;

import model.CalendarService;
import view.IView;

/**
 * Parses and executes commands entered by the user.
 * Updated to allow view changes.
 */
public class CommandParser {
  private final CalendarService service;
  private IView view;

  /**
   * Initializes the command parser.
   *
   * @param service The calendar service instance.
   * @param view    The user interface instance.
   */
  public CommandParser(CalendarService service, IView view) {
    this.service = service;
    this.view = view;
  }

  /**
   * Parses a command string into parts while preserving quoted strings.
   *
   * @param command The command string to parse.
   * @return A list of command parts, with quoted strings preserved as single elements.
   */
  public static List<String> parseCommand(String command) {
    List<String> parts = new ArrayList<>();
    boolean insideQuotes = false;
    StringBuilder currentPart = new StringBuilder();

    for (int i = 0; i < command.length(); i++) {
      char c = command.charAt(i);
      if (c == '"') {
        insideQuotes = !insideQuotes;
        currentPart.append(c);
      } else if (c == ' ' && !insideQuotes) {
        if (currentPart.length() > 0) {
          parts.add(currentPart.toString());
          currentPart = new StringBuilder();
        }
      } else {
        currentPart.append(c);
      }
    }

    if (currentPart.length() > 0) {
      parts.add(currentPart.toString());
    }

    return parts;
  }

  /**
   * Identifies and returns the appropriate command handler.
   *
   * @param rawCommand The user input command.
   * @param service    The calendar service.
   * @param view       The user interface.
   * @return An instance of ICommand that matches the given command.
   */
  public static ICommand getCommand(String rawCommand, CalendarService service, IView view) {
    String lower = rawCommand.toLowerCase();

    if (lower.startsWith("create calendar")) {
      return new CreateCalendarCommand(rawCommand, service, view);
    } else if (lower.startsWith("edit calendar")) {
      return new EditCalendarCommand(rawCommand, service, view);
    } else if (lower.startsWith("use calendar")) {
      return new UseCalendarCommand(rawCommand, service, view);
    } else if (lower.equals("list calendars")) {
      return new ListCalendarsCommand(rawCommand, service, view);
    }

    else if (lower.startsWith("create event")) {
      return new CreateEventCommand(rawCommand, service, view);
    } else if (lower.startsWith("print events")) {
      return new PrintEventsCommand(rawCommand, service, view);
    } else if (lower.startsWith("edit event ") || lower.startsWith("edit events ")) {
      return new EditEventCommand(rawCommand, service, view);
    } else if (lower.startsWith("show status on ")) {
      return new ShowStatusCommand(rawCommand, service, view);
    } else if (lower.startsWith("export cal ")) {
      return new ExportCalCommand(rawCommand, service, view);
    }

    else if (lower.startsWith("copy event ") || lower.startsWith("copy events ")) {
      return new CopyEventCommand(rawCommand, service, view);
    }

    else if (lower.equals("exit")) {
      return new ExitCommand(rawCommand, service, view);
    } else {
      haltWithError(rawCommand, "Reason: Unrecognized command type. Allowed commands:"
              + " create calendar, edit calendar, use calendar, list calendars, create event, "
              + "print events, edit event,"
              + " show status on, export cal, copy event, copy events, exit", view);
      return null;
    }
  }

  /**
   * Displays an error message and terminates execution.
   *
   * @param command The user command that caused the error.
   * @param reason  The reason for the error.
   * @param view    The user interface instance.
   */
  public static void haltWithError(String command, String reason, IView view) {
    String errorMsg = "Invalid command: [" + command + "].\n" + reason;
    view.showError(errorMsg);
  }

  /**
   * Updates the view used by this parser.
   *
   * @param view The new view to use
   */
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * Parses and executes a command.
   *
   * @param command The user input command.
   * @return true if the command executes successfully, false otherwise
   */
  public boolean parseAndExecute(String command) {
    if (command == null) {
      haltWithError("null", "Command cannot be null.", view);
      return false;
    }
    command = command.trim();
    if (command.isEmpty()) {
      haltWithError(command, "Command cannot be empty.", view);
      return false;
    }

    ICommand cmd = getCommand(command, service, view);
    if (cmd == null) {
      return false;
    }

    if (!(cmd instanceof CreateCalendarCommand ||
            cmd instanceof UseCalendarCommand ||
            cmd instanceof ListCalendarsCommand ||
            cmd instanceof ExitCommand)) {
      String activeName = service.getCalendarManager().getActiveCalendarName();
      if (activeName == null) {
        haltWithError(command, "No active calendar selected. Use 'use calendar "
                + "--name <calendarName>' first.", view);
        return false;
      }
    }

    return cmd.execute();
  }
}