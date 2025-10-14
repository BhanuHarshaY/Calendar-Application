package controller;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import view.IView;

/**
 * Command handler for creating a new calendar.
 */
public class CreateCalendarCommand extends AbstractCommand {
  private static final Pattern NAME_PATTERN = Pattern.compile("--name\\s+([^\\s]+)",
          Pattern.CASE_INSENSITIVE);
  private static final Pattern TIMEZONE_PATTERN = Pattern.compile("--timezone\\"
                  + "s+([^\\s]+/[^\\s]+)",
          Pattern.CASE_INSENSITIVE);

  /**
   * Constructs a CreateCalendarCommand with the specified parameters.
   *
   * @param rawCommand The raw command string.
   * @param service    The calendar service.
   * @param view       The user interface.
   */
  public CreateCalendarCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the create calendar command.
   *
   * @return True if successful, false otherwise.
   */
  @Override
  public boolean execute() {
    Matcher nameMatcher = NAME_PATTERN.matcher(rawCommand);
    if (!nameMatcher.find()) {
      CommandParser.haltWithError(rawCommand, "Calendar name must be specified with "
              + "--name", view);
      return false;
    }
    String calendarName = nameMatcher.group(1);

    Matcher timezoneMatcher = TIMEZONE_PATTERN.matcher(rawCommand);
    if (!timezoneMatcher.find()) {
      CommandParser.haltWithError(rawCommand, "Timezone must be specified with"
              + " --timezone in area/location format", view);
      return false;
    }
    String timezone = timezoneMatcher.group(1);

    try {
      boolean success = service.createCalendar(calendarName, timezone);
      if (!success) {
        CommandParser.haltWithError(rawCommand, "Calendar with name '" + calendarName
                + "' already exists", view);
        return false;
      }
      view.showInfo("Calendar '" + calendarName + "' created successfully with timezone "
              + timezone);
      return true;
    } catch (IllegalArgumentException e) {
      CommandParser.haltWithError(rawCommand, e.getMessage(), view);
      return false;
    }
  }
}