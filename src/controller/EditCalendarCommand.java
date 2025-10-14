package controller;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import view.IView;

/**
 * Command handler for editing calendar properties.
 */
public class EditCalendarCommand extends AbstractCommand {
  private static final Pattern STANDARD_FORMAT = Pattern.compile(
          "--name\\s+([^\\s]+)\\s+--property\\s+([^\\s]+)\\s+([^\\s]+)",
          Pattern.CASE_INSENSITIVE);

  /**
   * Constructs an EditCalendarCommand with the specified parameters.
   *
   * @param rawCommand The raw command string.
   * @param service    The calendar service.
   * @param view       The user interface.
   */
  public EditCalendarCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the edit calendar command, updating specified properties.
   *
   * @return True if successful, false otherwise.
   */
  @Override
  public boolean execute() {
    Matcher matcher = STANDARD_FORMAT.matcher(rawCommand);

    if (!matcher.find()) {
      CommandParser.haltWithError(rawCommand,
              "Calendar name and property must be specified. Format: edit calendar "
                      + "--name <name-of-calendar> --property <property-name> <new-prop"
                      + "erty-value>", view);
      return false;
    }

    String calendarName = matcher.group(1);
    String propertyName = matcher.group(2).toLowerCase();
    String newValue = matcher.group(3);

    if (!propertyName.equals("name") && !propertyName.equals("timezone")) {
      CommandParser.haltWithError(rawCommand, "Invalid property: " + propertyName
              + ". Valid properties are 'name' and 'timezone'", view);
      return false;
    }

    try {
      boolean success = service.editCalendar(calendarName, propertyName, newValue);
      if (!success) {
        if (propertyName.equals("name")) {
          CommandParser.haltWithError(rawCommand, "Failed to rename calendar. "
                  + "Either the calendar '"
                  + calendarName + "' doesn't exist or another calendar already uses the name '"
                  + newValue + "'", view);
        } else {
          CommandParser.haltWithError(rawCommand, "Failed to update calendar timezone."
                  + " Invalid timezone or calendar not found", view);
        }
        return false;
      }

      if (propertyName.equals("name")) {
        view.showInfo("Calendar renamed from '" + calendarName + "' to '" + newValue + "'");
      } else {
        view.showInfo("Calendar '" + calendarName + "' timezone updated to " + newValue);
      }

      return true;
    } catch (IllegalArgumentException e) {
      CommandParser.haltWithError(rawCommand, e.getMessage(), view);
      return false;
    }
  }
}