package controller;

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
 * Tests for CreateCalendarCommand class.
 */
public class CreateCalendarCommandTest {
  private CalendarService service;
  private ConsoleView view;
  private CommandParser parser;

  /**
   * Sets up test environment before each test.
   */
  @Before
  public void setup() {
    CalendarManager manager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    service = new CalendarService(manager);
    view = new ConsoleView();
    parser = new CommandParser(service, view);
  }

  /**
   * Tests executing valid command.
   */
  @Test
  public void testExecuteValid() {
    CreateCalendarCommand cmd = new CreateCalendarCommand(
            "create calendar --name Work --timezone America/New_York", service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests executing with invalid timezone.
   */
  @Test
  public void testExecuteInvalidTimezone() {
    CreateCalendarCommand cmd = new CreateCalendarCommand(
            "create calendar --name Work --timezone Invalid/Zone", service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests successful calendar creation message.
   */
  @Test
  public void testCreateCalendarSuccess_printsMessage() {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outContent));
    try {
      parser.parseAndExecute("create calendar --name MyCal --timezone Etc/UTC");
      String output = outContent.toString();
      assertTrue("Should contain success message", output
              .contains("Calendar 'MyCal' created successfully"));
    } finally {
      System.setOut(System.out);
    }
  }

  /**
   * Tests missing calendar name.
   */
  @Test
  public void testMissingName() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      CreateCalendarCommand cmd = new CreateCalendarCommand(
              "create calendar --timezone America/New_York", service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should contain error message for missing name",
              output.contains("Calendar name must be specified with --name"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests missing timezone.
   */
  @Test
  public void testMissingTimezone() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      CreateCalendarCommand cmd = new CreateCalendarCommand(
              "create calendar --name Work", service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should contain error message for missing timezone",
              output.contains("Timezone must be specified with --timezone"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests creating existing calendar.
   */
  @Test
  public void testCalendarAlreadyExists() {
    CreateCalendarCommand cmd1 = new CreateCalendarCommand(
            "create calendar --name Work --timezone America/New_York", service, view);
    assertTrue(cmd1.execute());

    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      CreateCalendarCommand cmd2 = new CreateCalendarCommand(
              "create calendar --name Work --timezone America/New_York", service, view);
      assertFalse(cmd2.execute());
      String output = errContent.toString();
      assertTrue("Should contain error message for calendar already exists",
              output.contains("Calendar with name 'Work' already exists"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests exception during calendar creation.
   */
  @Test
  public void testExceptionDuringCreation() {
    CalendarManager manager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    CalendarService exceptionService = new ExceptionCalendarService(manager);
    ConsoleView localView = new ConsoleView();
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      CreateCalendarCommand cmd = new CreateCalendarCommand(
              "create calendar --name TestCal --timezone America/New_York",
              exceptionService, localView);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should contain exception message",
              output.contains("Forced exception for test"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Custom CalendarService that forces exceptions for testing.
   */
  private static class ExceptionCalendarService extends CalendarService {
    /**
     * Creates exception-throwing service.
     */
    public ExceptionCalendarService(CalendarManager manager) {
      super(manager);
    }

    /**
     * Always throws exception.
     */
    @Override
    public boolean createCalendar(String calendarName, String timezone) {
      throw new IllegalArgumentException("Forced exception for test");
    }
  }
}