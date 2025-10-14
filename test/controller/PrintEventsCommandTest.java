package controller;

import model.CalendarManager;
import model.CalendarService;
import model.Event;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import view.ConsoleView;
import view.IView;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * Tests for PrintEventsCommand.
 */
public class PrintEventsCommandTest {
  private CalendarService service;
  private IView view;
  private ByteArrayOutputStream outContent;
  private ByteArrayOutputStream errContent;
  private PrintStream originalOut;
  private PrintStream originalErr;

  /**
   * Sets up test environment before each test.
   */
  @Before
  public void setUp() {
    service = new CalendarService(new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    });
    view = new ConsoleView();
    outContent = new ByteArrayOutputStream();
    errContent = new ByteArrayOutputStream();
    originalOut = System.out;
    originalErr = System.err;
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
    service.createCalendar("Default", ZoneId.systemDefault().toString());
    service.useCalendar("Default");
  }

  /**
   * Tests printing events on a valid date with events.
   */
  @Test
  public void testPrintEventsOn_validDate_withEvents() {
    service.getCalendar().addEvent(new Event("Meeting", LocalDateTime.of(2025,
            1, 1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0),
            "Room1", "Team sync", false));
    PrintEventsCommand cmd = new PrintEventsCommand("print events on 2025-01-01",
            service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-01-01"));
    assertTrue(output.contains("Meeting (2025-01-01T09:00 to 2025-01-01T10:00"));
  }

  /**
   * Tests printing events on a valid date with no events.
   */
  @Test
  public void testPrintEventsOn_validDate_noEvents() {
    PrintEventsCommand cmd = new PrintEventsCommand("print events on 2025-01-01",
            service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("No events on 2025-01-01"));
  }

  /**
   * Tests printing events with an invalid date.
   */
  @Test
  public void testPrintEventsOn_invalidDate() {
    PrintEventsCommand cmd = new PrintEventsCommand("print events on invalid-date",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid date format: invalid-date"));
  }

  /**
   * Tests printing events in a range on the same day with events.
   */
  @Test
  public void testPrintEventsRange_sameDayWithEvents() {
    service.getCalendar().addEvent(new Event("Meeting", LocalDateTime.of(2025,
            1, 1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0),
            "Room1", "Team sync", false));
    PrintEventsCommand cmd = new PrintEventsCommand("print events from 2025-01"
            + "-01T08:00 to 2025-01-01T12:00", service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-01-01"));
    assertTrue(output.contains("Meeting (2025-01-01T09:00 to 2025-01-01T10:00"));
  }

  /**
   * Tests printing events in a range on the same day with no events.
   */
  @Test
  public void testPrintEventsRange_sameDayNoEvents() {
    PrintEventsCommand cmd = new PrintEventsCommand("print events from 202"
            + "5-01-01T08:00 to 2025-01-01T12:00", service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("No events on 2025-01-01"));
  }

  /**
   * Tests printing events across multiple days.
   */
  @Test
  public void testPrintEventsRange_multiDay() {
    service.getCalendar().addEvent(new Event("Day1 Event",
            LocalDateTime.of(2025, 1, 1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0),
            "Room1", "Day1 sync", false));
    service.getCalendar().addEvent(new Event("Day2 Event",
            LocalDateTime.of(2025, 1, 2, 14, 0),
            LocalDateTime.of(2025, 1, 2, 15, 0),
            "Room2", "Day2 sync", false));
    PrintEventsCommand cmd = new PrintEventsCommand("print events from 2025-01"
            + "-01T08:00 to 2025-01-02T16:00", service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("Events from 2025-01-01T08:00 to 2025-01-02T16:00"));
    assertTrue(output.contains("Events on 2025-01-01"));
    assertTrue(output.contains("Day1 Event"));
    assertTrue(output.contains("Events on 2025-01-02"));
    assertTrue(output.contains("Day2 Event"));
  }

  /**
   * Tests printing events with invalid datetime format in range.
   */
  @Test
  public void testPrintEventsRange_invalidDateTimeParse() {
    PrintEventsCommand cmd = new PrintEventsCommand("print events from invalid "
            + "to 2025-01-01T12:00", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid datetime format in range query"));
  }

  /**
   * Tests printing events with invalid range format.
   */
  @Test
  public void testPrintEventsRange_invalidFormat() {
    PrintEventsCommand cmd = new PrintEventsCommand("print events from"
            + " 2025-01-01T08:00", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid range print events format"));
  }

  /**
   * Tests printing events with invalid command format.
   */
  @Test
  public void testPrintEventsInvalidCommand_noOnNoFrom() {
    PrintEventsCommand cmd = new PrintEventsCommand("print events", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Print events requires 'on' followed by a date or a valid range"));
  }

  /**
   * Cleans up after each test.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
  }
}