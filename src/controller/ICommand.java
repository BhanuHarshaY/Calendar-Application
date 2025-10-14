package controller;

/**
 * Represents a command that can be executed in the application.
 */
public interface ICommand {

  /**
   * Executes the command.
   *
   * @return {@code true} if execution is successful, otherwise {@code false}.
   */
  boolean execute();
}
