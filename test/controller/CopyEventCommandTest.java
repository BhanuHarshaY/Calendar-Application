package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;

import model.CalendarManager;
import model.CalendarService;
import model.Event;
import model.IEvent;
import view.ConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for CopyEventCommand class.
 */
public class CopyEventCommandTest {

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
    service = new CalendarService(new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    });
    view = new ConsoleView();

    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");

    outContent = new ByteArrayOutputStream();
    errContent = new ByteArrayOutputStream();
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
   * Tests copying single event successfully.
   */
  @Test
  public void testCopySingleEventSuccess() {
    service.useCalendar("SourceCal");
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "Office", "Discuss project", false);
    service.getCalendar().addEvent(event);

    String command = "copy event \"Meeting\" on 2024-04-01T09:00 --target TargetCal to"
            + " 2024-04-01T10:00";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertTrue("Copy event command should succeed", result);

    service.useCalendar("TargetCal");
    List<IEvent> targetEvents = service.getCalendar().getEvents();
    assertTrue("Target should have 'Meeting' event",
            targetEvents.stream().anyMatch(ev -> "Meeting".equals(ev.getSubject())));
  }

  /**
   * Tests copying non-existent event.
   */
  @Test
  public void testCopySingleEventFailure_NoEventFound() {
    service.useCalendar("SourceCal");
    String command = "copy event \"NonExistent\" on 2024-04-01T09:00 --target TargetCal to"
            + " 2024-04-01T10:00";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertFalse("Should fail if event doesn't exist", result);

    String errOutput = errContent.toString();
    assertTrue("Should print an error about failing to copy",
            errOutput.contains("Failed to copy event"));
  }

  /**
   * Tests copying events on date with no events.
   */
  @Test
  public void testCopyEventsOn_noEventsToCopy() {
    service.useCalendar("SourceCal");
    String command = "copy events on 2024-04-01 --target TargetCal to 2024-04-02";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertTrue(result);

    String output = outContent.toString();
    assertTrue("Should mention no events were copied",
            output.contains("No events were copied"));
  }

  /**
   * Tests successfully copying events on date.
   */
  @Test
  public void testCopyEventsOn_success() {
    service.useCalendar("SourceCal");
    service.getCalendar().addEvent(new Event("Seminar",
            LocalDateTime.of(2024, 4, 1, 14, 0),
            LocalDateTime.of(2024, 4, 1, 15, 0),
            "Auditorium", "Tech talk", false));

    String command = "copy events on 2024-04-01 --target TargetCal to 2024-04-02";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertTrue(result);

    service.useCalendar("TargetCal");
    List<IEvent> targetEvents = service.getCalendar().getEvents();
    assertTrue(targetEvents.stream().anyMatch(ev -> "Seminar".equals(ev.getSubject())));
  }

  /**
   * Tests copying events with invalid date range.
   */
  @Test
  public void testCopyEventsBetween_invalidRange() {
    service.useCalendar("SourceCal");
    String command = "copy events between 2024-04-10 and 2024-04-01 --target TargetCal "
            + "to 2024-04-05";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertFalse(result);

    String errOutput = errContent.toString();
    assertTrue(errOutput.contains("End date cannot be before start date"));
  }

  /**
   * Tests successfully copying events between dates.
   */
  @Test
  public void testCopyEventsBetween_success() {
    service.useCalendar("SourceCal");
    service.getCalendar().addEvent(new Event("Workshop",
            LocalDateTime.of(2024, 4, 2, 10, 0),
            LocalDateTime.of(2024, 4, 2, 12, 0),
            "Lab", "Hands-on session", false));

    String command = "copy events between 2024-04-01 and 2024-04-03 --target TargetCal "
            + "to 2024-04-05";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertTrue(result);

    service.useCalendar("TargetCal");
    List<IEvent> targetEvents = service.getCalendar().getEvents();
    assertTrue(targetEvents.stream().anyMatch(ev -> "Workshop".equals(ev.getSubject())));
  }

  /**
   * Tests copying event with invalid format.
   */
  @Test
  public void testCopyEventCommand_invalidFormat() {
    String command = "copy something invalid";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertFalse(result);

    String errOutput = errContent.toString();
    assertTrue("Should mention invalid copy command format",
            errOutput.contains("Invalid copy command format"));
  }

  /**
   * Tests copying single event with invalid date.
   */
  @Test
  public void testCopySingleEvent_invalidDate() {
    service.useCalendar("SourceCal");
    String command = "copy event \"Meeting\" on BADTIME --target TargetCal to 2024-04-01T10:00";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);

    boolean result = copyCmd.execute();
    assertFalse(result);

    String errOutput = errContent.toString();
    assertTrue("Should mention invalid date/time format",
            errOutput.contains("Invalid date/time format:"));
  }

  /**
   * Tests copying events on invalid date.
   */
  @Test
  public void testCopyEventsOn_invalidDate() {
    service.useCalendar("SourceCal");
    String command = "copy events on BADDATE --target TargetCal to 2024-04-02";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);

    boolean result = copyCmd.execute();
    assertFalse(result);

    String errOutput = errContent.toString();
    assertTrue("Should mention invalid date format:",
            errOutput.contains("Invalid date format:"));
  }

  /**
   * Tests copying events between invalid dates.
   */
  @Test
  public void testCopyEventsBetween_invalidDate() {
    service.useCalendar("SourceCal");
    String command = "copy events between BADDATE and 2024-04-03 --target TargetCal to 2024-04-05";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);

    boolean result = copyCmd.execute();
    assertFalse(result);

    String errOutput = errContent.toString();
    assertTrue(errOutput.contains("Invalid date format:"));
  }

  /**
   * Tests copying events between dates with no events.
   */
  @Test
  public void testCopyEventsBetween_noEvents() {
    service.useCalendar("SourceCal");
    String command = "copy events between 2024-04-01 and 2024-04-03 --target TargetCal "
            + "to 2024-04-05";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);

    boolean result = copyCmd.execute();
    assertTrue(result);

    String output = outContent.toString();
    assertTrue("Should mention 'No events were copied' if 0 events",
            output.contains("No events were copied"));
  }

  /**
   * Tests copying event with invalid format and checks error message.
   */
  @Test
  public void testCopyEventCommand_invalidFormat_checkErrorMessage() {
    String command = "copy something invalid";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertFalse(result);

    String errOutput = errContent.toString();
    assertTrue(errOutput.contains("Invalid copy command format."));
  }

  /**
   * Tests copying event within same calendar.
   */
  @Test
  public void testCopyEventInSameCalendar() {
    service.useCalendar("SourceCal");
    IEvent originalEvent = new Event("Team Meeting",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "Conference Room", "Weekly sync", false);
    service.getCalendar().addEvent(originalEvent);

    String command = "copy event \"Team Meeting\" on 2024-04-01T09:00 --target "
            + "SourceCal to 2024-04-01T14:00";
    CopyEventCommand copyCmd = new CopyEventCommand(command, service, view);
    boolean result = copyCmd.execute();
    assertTrue("Copy event within same calendar should succeed", result);

    List<IEvent> events = service.getCalendar().getEvents();
    assertEquals("Calendar should have 2 events after copying", 2, events.size());

    assertTrue("Original event should still exist",
            events.stream().anyMatch(ev ->
                    "Team Meeting".equals(ev.getSubject()) &&
                            ev.getStartDateTime().equals(LocalDateTime.of(2024,
                                    4, 1, 9, 0)) &&
                            ev.getEnd().equals(LocalDateTime.of(2024, 4,
                                    1, 10, 0))
            ));

    assertTrue("Copied event should exist with new time",
            events.stream().anyMatch(ev ->
                    "Team Meeting".equals(ev.getSubject()) &&
                            ev.getStartDateTime().equals(LocalDateTime.of(2024,
                                    4, 1, 14, 0)) &&
                            ev.getEnd().equals(LocalDateTime.of(2024, 4,
                                    1, 15, 0))
            ));

    String errOutput = errContent.toString();
    assertTrue("No error should be printed", errOutput.isEmpty());
  }
}