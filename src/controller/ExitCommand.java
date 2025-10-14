package controller;

import model.CalendarService;
import view.IView;

/**
 * Handles the "exit" command, allowing the user to terminate the application.
 */
public class ExitCommand extends AbstractCommand {

  /**
   * Constructs an ExitCommand instance.
   *
   * @param rawCommand The raw user input command.
   * @param service    The calendar service instance.
   * @param view       The user interface for displaying output.
   */
  public ExitCommand(String rawCommand, CalendarService service, IView view) {
    super(rawCommand, service, view);
  }

  /**
   * Executes the exit command.
   *
   * @return Always returns {@code true} as no action is required.
   */
  @Override
  public boolean execute() {
    return true;
  }
}