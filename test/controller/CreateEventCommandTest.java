package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for CreateEventCommand class.
 */
public class CreateEventCommandTest {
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
  public void setup() {
    CalendarManager manager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    service = new CalendarService(manager);
    view = new ConsoleView();
    service.createCalendar("Work", "America/New_York");
    service.useCalendar("Work");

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
   * Tests creating valid single event.
   */
  @Test
  public void testCreateSingleEventValid() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00"
                    + " with location \"Office\"",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests creating conflicting single event.
   */
  @Test
  public void testCreateSingleEventConflict() {
    CreateEventCommand cmd1 = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00",
            service, view);
    assertTrue(cmd1.execute());

    CreateEventCommand cmd2 = new CreateEventCommand(
            "create event \"Overlap\" from 2024-04-01T09:30 to 2024-04-01T10:30",
            service, view);
    assertFalse(cmd2.execute());
  }

  /**
   * Tests creating recurring event.
   */
  @Test
  public void testCreateRecurringEvent() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Yoga\" on 2024-04-01 repeats MWF for 3 times",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests extracting empty subject.
   */
  @Test
  public void testExtractSubjectEmptyString() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"\" on 2024-04-01", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Event subject cannot be empty"));
  }

  /**
   * Tests error handling for subject extraction.
   */
  @Test
  public void testExtractSubjectErrorHandling() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event on 2024-04-01", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Unable to parse event subject"));
  }

  /**
   * Tests recurring event with invalid start date.
   */
  @Test
  public void testRecurringEventInvalidStartDateFormat() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Yoga\" on invalid-date repeats MWF for 3 times",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Reason:Invalid recurring all-day event format"));
  }

  /**
   * Tests time-specific recurring event.
   */
  @Test
  public void testTimeSpecificRecurringEventWithTime() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" on 2024-04-01T09:00 repeats M until "
                    + "2024-04-05T10:00",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests valid recurring event with until date.
   */
  @Test
  public void testValidRecurringEventWithUntilDate() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Weekly Meeting\" on 2024-04-01 repeats MW until"
                    + " 2024-04-15",
            service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("Event created successfully"));
  }

  /**
   * Tests event creation verification.
   */
  @Test
  public void testAddEventCallVerification() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Test\" on 2024-04-01", service, view);
    assertTrue(cmd.execute());
    assertEquals(1, service.getCalendar().getEvents().size());
  }

  /**
   * Tests info display verification.
   */
  @Test
  public void testShowInfoCallVerification() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Test\" on 2024-04-01", service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("Event created successfully"));
  }

  /**
   * Tests recurring event with zero occurrences.
   */
  @Test
  public void testRecurringEventZeroOccurrencesBoundary() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Yoga\" on 2024-04-01 repeats MWF for 0 times",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Occurrence count must be greater than 0"));
  }

  /**
   * Tests time-specific event conflict.
   */
  @Test
  public void testTimeSpecificEventConflict() {
    CreateEventCommand cmd1 = new CreateEventCommand(
            "create event \"Meeting1\" from 2024-04-01T09:00 to 2024-04-01T10:00",
            service, view);
    assertTrue(cmd1.execute());

    CreateEventCommand cmd2 = new CreateEventCommand(
            "create event \"Meeting2\" from 2024-04-01T09:30 to 2024-04-01T10:30",
            service, view);
    assertFalse(cmd2.execute());
    String output = errContent.toString();
    assertTrue(output.contains("conflicts with an existing event"));
  }

  /**
   * Tests recurring event with no generated occurrences.
   */
  @Test
  public void testRecurringEventNoOccurrencesGenerated() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Test\" on 2024-04-05 repeats M until 2024-04-01",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("No recurring events generated"));
  }

  /**
   * Tests creating all-day event.
   */
  @Test
  public void testCreateAllDayEvent() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Conference\" on 2024-04-15 with location \"Hall\"",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests creating event with invalid format.
   */
  @Test
  public void testCreateEventInvalidFormat() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Faulty\" invalid format",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests missing subject.
   */
  @Test
  public void testMissingSubject() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event on 2024-04-01", service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests recurring event with invalid date.
   */
  @Test
  public void testRecurringEventInvalidDate() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Yoga\" on 2024-04-XX repeats MWF for 3 times",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests recurring event with invalid occurrences.
   */
  @Test
  public void testRecurringEventInvalidOccurrences() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Yoga\" on 2024-04-01 repeats MWF for abc times",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Reason:Invalid event creation format"));
  }

  /**
   * Tests recurring event with invalid until date.
   */
  @Test
  public void testRecurringEventUntilInvalidDate() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event Workshop on 2024-05-01 repeats MW until invalid-date",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests all-day event with invalid date.
   */
  @Test
  public void testAllDayEventInvalidDate() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Conference\" on invalid-date with location \"Hall\"",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests time-specific event with invalid time spec.
   */
  @Test
  public void testTimeSpecificEventInvalidTimeSpec() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00", service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests time-specific event with invalid datetime format.
   */
  @Test
  public void testTimeSpecificEventInvalidDatetimeFormat() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from invalid to 2024-04-01T10:00", service,
            view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests time-specific event with invalid recurrence pattern.
   */
  @Test
  public void testTimeSpecificEventInvalidRecurrencePattern() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00 "
                    + "repeats ",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests time-specific event with invalid occurrence count.
   */
  @Test
  public void testTimeSpecificEventInvalidOccurrenceCount() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00 "
                    + "repeats F for abc times",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests time-specific event with invalid recurrence format.
   */
  @Test
  public void testTimeSpecificEventInvalidRecurrenceFormat() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00"
                    + " repeats F something",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests time-specific event recurring for count.
   */
  @Test
  public void testTimeSpecificEventRecurringFor() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00"
                    + " repeats F for 3 times",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests time-specific event recurring until date.
   */
  @Test
  public void testTimeSpecificEventRecurringUntil() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" from 2024-04-01T09:00 to 2024-04-01T10:00"
                    + " repeats F until 2024-04-05T10:00",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests recurring event with no occurrences.
   */
  @Test
  public void testRecurringEventWithNoOccurrences() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Workshop\" on 2024-05-01 repeats MW for 0 times",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests creating recurring event with conflict.
   */
  @Test
  public void testCreateRecurringEventWithConflict() {
    CreateEventCommand cmd1 = new CreateEventCommand(
            "create event \"Team Sync\" from 2024-04-01T09:00 to 2024-04-01T10:00",
            service, view);
    assertTrue(cmd1.execute());
    outContent.reset();
    errContent.reset();

    CreateEventCommand cmd2 = new CreateEventCommand(
            "create event \"Daily Standup\" from 2024-04-01T09:30 to 2024-04-01"
                    + "T10:30 repeats MTW for 3 times",
            service, view);
    assertFalse(cmd2.execute());
    String errOutput = errContent.toString();
    assertTrue(errOutput.contains("conflicts with an existing event"));
    assertEquals(1, service.getCalendar().getEvents().size());
  }

  /**
   * Tests extracting subject without quotes.
   */
  @Test
  public void testExtractSubjectNoQuotes() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event Meeting on 2024-04-01", service, view);
    assertTrue(cmd.execute());
    assertEquals("Meeting", service.getCalendar().getEvents().get(0).getSubject());
  }

  /**
   * Tests extracting absent description.
   */
  @Test
  public void testExtractDescriptionAbsent() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Test\" on 2024-04-01", service, view);
    assertTrue(cmd.execute());
    assertEquals("", service.getCalendar().getEvents().get(0).getDescription());
  }

  /**
   * Tests extracting absent location.
   */
  @Test
  public void testExtractLocationAbsent() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Test\" on 2024-04-01", service, view);
    assertTrue(cmd.execute());
    assertEquals("", service.getCalendar().getEvents().get(0).getLocation());
  }

  /**
   * Tests recurring event with invalid format.
   */
  @Test
  public void testRecurringEventWithOccurrencesInvalidFormat() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Yoga\" on 2024-04-01 repeats XYZ for 3 times",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid recurring all-day event format"));
  }

  /**
   * Tests time-specific event with invalid from/to order.
   */
  @Test
  public void testTimeSpecificEventInvalidFromToOrder() {
    CreateEventCommand cmd = new CreateEventCommand(
            "create event \"Meeting\" to 2024-04-01T10:00 from 2024-04-01T09:00",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid time specification"));
  }
}