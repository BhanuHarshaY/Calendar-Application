package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.CalendarService;
import view.IView;

/**
 * Handles the "show status on" command, checking whether the calendar is busy or available
 * at a given time.
 */
public class ShowStatusCommand extends AbstractCommand {
  private final DateTimeFormatter dateTimeFormatter =
          DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Constructs a ShowStatusCommand instance.
   *
   * @param rawCommand The raw user input command.
   * @param service    The calendar service instance.
   * @param view       The user interface for displaying output.
   */
  public ShowStatusCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the show status command.
   * Checks if the calendar is busy or available at the specified datetime.
   *
   * @return True if the command executes successfully, false otherwise.
   */
  @Override
  public boolean execute() {
    Pattern statusPattern = Pattern.compile("show status on ([^ ]+)",
            Pattern.CASE_INSENSITIVE);
    Matcher matcher = statusPattern.matcher(rawCommand);

    if (!matcher.find()) {
      CommandParser.haltWithError(rawCommand, "Invalid show status format. Expected: "
              + "show status on <datetime>", view);
      return false;
    }

    String dateTimeStr = matcher.group(1);
    Temporal queryTime;

    try {
      queryTime = LocalDateTime.parse(dateTimeStr, dateTimeFormatter);
    } catch (DateTimeParseException e) {
      CommandParser.haltWithError(rawCommand, "Invalid datetime format: "
              + dateTimeStr, view);
      return false;
    }

    boolean busy = service.getCalendar().isBusy(queryTime);

    if (busy) {
      System.out.println("Busy");
    } else {
      System.out.println("Available");
    }

    return true;
  }
}