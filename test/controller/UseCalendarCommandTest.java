package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for UseCalendarCommand.
 */
public class UseCalendarCommandTest {
  private ByteArrayOutputStream outContent;
  private ByteArrayOutputStream errContent;
  private CalendarService service;
  private ConsoleView view;
  private PrintStream originalOut;
  private PrintStream originalErr;

  /**
   * Sets up test environment before each test.
   */
  @Before
  public void setUp() {
    outContent = new ByteArrayOutputStream();
    errContent = new ByteArrayOutputStream();
    CalendarManager manager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    service = new CalendarService(manager);
    view = new ConsoleView();
    originalOut = System.out;
    originalErr = System.err;
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
  }

  /**
   * Cleans up after each test.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
    outContent.reset();
    errContent.reset();
  }

  /**
   * Tests using a valid calendar.
   */
  @Test
  public void testUseCalendarValid() {
    service.createCalendar("TestCal", "America/New_York");
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name TestCal",
            service, view);
    boolean result = cmd.execute();
    assertTrue("Command should succeed when calendar exists", result);
    String output = outContent.toString();
    assertTrue("Expected success message in output", output.contains("Now using calendar"
            + ": TestCal"));
  }

  /**
   * Tests using a calendar with missing name.
   */
  @Test
  public void testUseCalendarMissingName() {
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar", service, view);
    boolean result = cmd.execute();
    assertFalse("Command should fail when calendar name is missing", result);
    String errors = errContent.toString();
    assertTrue("Expected error message about missing calendar name",
            errors.contains("Calendar name must be specified with --name"));
  }

  /**
   * Tests using a non-existent calendar.
   */
  @Test
  public void testUseCalendarNonexistent() {
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name No"
            + "nExistent", service, view);
    boolean result = cmd.execute();
    assertFalse("Command should fail when calendar is not found", result);
    String errors = errContent.toString();
    assertTrue("Expected error message about calendar not found",
            errors.contains("Calendar 'NonExistent' not found"));
  }

  /**
   * Tests using a calendar with quoted name.
   */
  @Test
  public void testUseCalendarQuotedValid() {
    service.createCalendar("QuotedCal", "America/New_York");
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name "
            + "\"QuotedCal\"", service, view);
    boolean result = cmd.execute();
    assertTrue("Command should succeed with quoted name", result);
    String output = outContent.toString();
    assertTrue("Expected success message with unquoted name", output.contains("Now using"
            + " calendar: QuotedCal"));
  }

  /**
   * Tests using a calendar with open quote in name.
   */
  @Test
  public void testUseCalendarOpenQuote() {
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name \"OpenQuote",
            service, view);
    boolean result = cmd.execute();
    assertFalse("Command should fail for non-existent calendar with open quote", result);
    String errors = errContent.toString();
    assertTrue("Expected error for non-existent calendar with unstripped quote",
            errors.contains("Calendar '\"OpenQuote' not found"));
  }

  /**
   * Tests using a calendar with close quote only in name.
   */
  @Test
  public void testUseCalendarCloseQuoteOnly() {
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name CloseQuote\"",
            service, view);
    boolean result = cmd.execute();
    assertFalse("Command should fail for non-existent calendar with close quote only",
            result);
    String errors = errContent.toString();
    assertTrue("Expected error for non-existent calendar",
            errors.contains("Calendar 'CloseQuote\"' not found"));
  }

  /**
   * Tests using a calendar with short quoted name.
   */
  @Test
  public void testUseCalendarShortQuotedName() {
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name \"T\"",
            service, view);
    boolean result = cmd.execute();
    assertFalse("Command should fail for non-existent short quoted name", result);
    String errors = errContent.toString();
    assertTrue("Expected error for non-existent calendar",
            errors.contains("Calendar 'T' not found"));
  }

  /**
   * Tests using a calendar with invalid format.
   */
  @Test
  public void testUseCalendarInvalidFormat() {
    UseCalendarCommand cmd = new UseCalendarCommand("use calendar --name",
            service, view);
    boolean result = cmd.execute();
    assertFalse("Command should fail with incomplete --name flag", result);
    String errors = errContent.toString();
    assertTrue("Expected error for missing name value",
            errors.contains("Calendar name must be specified with --name"));
  }
}