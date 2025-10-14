package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import model.CalendarManager;
import model.CalendarService;
import model.Event;
import model.IEvent;
import view.ConsoleView;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for ShowStatusCommand.
 */
public class ShowStatusCommandTest {
  private CalendarService service;
  private ConsoleView view;
  private ByteArrayOutputStream outContent;
  private ByteArrayOutputStream errContent;
  private PrintStream originalOut;
  private PrintStream originalErr;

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
    service.createCalendar("TestCal", "America/New_York");
    service.useCalendar("TestCal");
    view = new ConsoleView();
    originalOut = System.out;
    originalErr = System.err;
    outContent = new ByteArrayOutputStream();
    errContent = new ByteArrayOutputStream();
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
   * Tests showing status when busy.
   */
  @Test
  public void testShowStatusBusy() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2024, 5, 1, 10, 0),
            LocalDateTime.of(2024, 5, 1, 11, 0),
            "Office", "", false);
    service.getCalendar().addEvent(event);
    ShowStatusCommand cmd = new ShowStatusCommand(
            "show status on 2024-05-01T10:30",
            service, view);
    boolean result = cmd.execute();
    assertTrue("Command should execute successfully", result);
    String output = outContent.toString().trim();
    assertEquals("Busy", output);
  }

  /**
   * Tests showing status when available.
   */
  @Test
  public void testShowStatusAvailable() {
    ShowStatusCommand cmd = new ShowStatusCommand(
            "show status on 2024-05-01T12:00",
            service, view);
    boolean result = cmd.execute();
    assertTrue("Command should execute successfully", result);
    String output = outContent.toString().trim();
    assertEquals("Available", output);
  }

  /**
   * Tests showing status with invalid format.
   */
  @Test
  public void testShowStatusInvalidFormat() {
    ShowStatusCommand cmd = new ShowStatusCommand(
            "show status",
            service, view);
    boolean result = cmd.execute();
    assertFalse("Should fail because of invalid format", result);
    String errors = errContent.toString();
    assertTrue("Error message should mention expected format",
            errors.contains("Invalid show status format. Expected: show status on <datetime>"));
  }

  /**
   * Tests showing status with invalid datetime.
   */
  @Test
  public void testShowStatusInvalidDateTime() {
    ShowStatusCommand cmd = new ShowStatusCommand(
            "show status on BADTIME",
            service, view);
    boolean result = cmd.execute();
    assertFalse("Should fail due to invalid datetime format", result);
    String errors = errContent.toString();
    assertTrue("Error message should indicate invalid datetime format",
            errors.contains("Invalid datetime format: BADTIME"));
  }
}