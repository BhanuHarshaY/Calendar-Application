package controller;

import model.CalendarService;
import view.IView;

/**
 * Abstract base class for all command implementations.
 * Provides shared attributes and structure for executing commands.
 */
public abstract class AbstractCommand implements ICommand {

  /**
   * The raw command string entered by the user.
   */
  protected final String rawCommand;

  /**
   * The calendar service instance for executing command logic.
   */
  protected final CalendarService service;

  /**
   * The user interface instance for displaying output.
   */
  protected final IView view;

  /**
   * Constructs a new command with the given parameters.
   *
   * @param rawCommand The raw user input command.
   * @param service    The calendar service for managing events.
   * @param view       The user interface for displaying results.
   */
  public AbstractCommand(String rawCommand, CalendarService service, IView view) {
    this.rawCommand = rawCommand;
    this.service = service;
    this.view = view;
  }
}