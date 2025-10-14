package controller;

import org.junit.Before;
import org.junit.Test;

import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;

import static org.junit.Assert.assertTrue;

/**
 * Tests for ExitCommand class.
 */
public class ExitCommandTest {
  private CalendarService service;
  private ConsoleView view;

  /**
   * Sets up test environment before each test.
   */
  @Before
  public void setup() {
    service = new CalendarService(new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    });
    view = new ConsoleView();
  }

  /**
   * Tests executing exit command.
   */
  @Test
  public void testExecuteExitCommand() {
    ExitCommand exitCommand = new ExitCommand("exit", service, view);
    assertTrue(exitCommand.execute());
  }
}