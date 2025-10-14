package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;
import static org.junit.Assert.assertTrue;

/**
 * Tests for ListCalendarsCommand.
 */
public class ListCalendarsCommandTest {
  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private CalendarService service;
  private ConsoleView consoleView;
  private PrintStream originalOut;

  /**
   * Sets up test environment before each test.
   */
  @Before
  public void setUp() {
    CalendarManager manager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    service = new CalendarService(manager);
    consoleView = new ConsoleView();
    originalOut = System.out;
    System.setOut(new PrintStream(outContent));
  }

  /**
   * Cleans up after each test.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    outContent.reset();
  }

  /**
   * Tests listing calendars when no calendars exist.
   */
  @Test
  public void testListCalendars_noCalendars() {
    ListCalendarsCommand cmd = new ListCalendarsCommand(
            "list calendars",
            service,
            consoleView
    );
    boolean result = cmd.execute();
    assertTrue("list calendars always returns true", result);
    String output = outContent.toString();
    assertTrue(
            "Should print 'Available Calendars:' at least",
            output.contains("Available Calendars:")
    );
  }

  /**
   * Tests listing calendars with two calendars (one active).
   */
  @Test
  public void testListCalendars_twoCalendarsOneActive() {
    service.createCalendar("Home", "America/New_York");
    service.createCalendar("Work", "Europe/Berlin");
    ListCalendarsCommand cmd = new ListCalendarsCommand(
            "list calendars",
            service,
            consoleView
    );
    boolean result = cmd.execute();
    assertTrue(result);
    String output = outContent.toString();
    assertTrue(
            "Should list the 'Home' calendar (active)",
            output.contains("* Home (active)")
    );
    assertTrue(
            "Should list the 'Work' calendar (not active)",
            output.contains("  Work")
    );
  }
}