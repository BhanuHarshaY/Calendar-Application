package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import model.CalendarManager;
import model.CalendarService;
import model.Event;
import model.IEvent;
import view.ConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import static org.junit.Assert.assertTrue;


/**
 * Tests for EditEventCommand class.
 */
public class EditEventCommandTest {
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
    view = new ConsoleView();
    service.createCalendar("MainCal", "America/New_York");
    service.useCalendar("MainCal");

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
   * Gets events by subject.
   */
  private List<IEvent> getEventsBySubject(String subject) {
    return service.getCalendar().getEvents().stream()
            .filter(e -> e.getSubject().equals(subject))
            .collect(Collectors.toList());
  }

  /**
   * Tests editing single event subject.
   */
  @Test
  public void testEditSingleEventRange_subjectChanged() {
    IEvent e = new Event("Meeting", LocalDateTime.of(2024, 5,
            1, 9, 0),
            LocalDateTime.of(2024, 5, 1, 10, 0),
            "Office", "Discuss plans", false);
    service.getCalendar().addEvent(e);
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject Meeting from 2024-05-01T08:00 to 2024-05-01T11:00"
                    + " with \"Team Sync\"",
            service, view);
    assertTrue(cmd.execute());
    List<IEvent> events = getEventsBySubject("Team Sync");
    assertEquals(1, events.size());
  }

  /**
   * Tests editing non-existent event.
   */
  @Test
  public void testEditSingleEventRange_noMatch() {
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject Nonexistent from 2024-05-01T08:00 to"
                    + " 2024-05-01T09:00 with \"Something\"",
            service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("No event found with name 'Nonexistent'"));
  }

  /**
   * Tests editing event with invalid property.
   */
  @Test
  public void testEditSingleEventRange_invalidProperty() {
    IEvent e = new Event("MyEvent", LocalDateTime.of(2024, 5,
            2, 10, 0),
            LocalDateTime.of(2024, 5, 2, 11, 0),
            "Office", "", false);
    service.getCalendar().addEvent(e);
    EditEventCommand cmd = new EditEventCommand(
            "edit event foo MyEvent from 2024-05-02T09:00 to 2024-05-02T12:00 with"
                    + " \"??\"",
            service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Invalid property: foo"));
  }

  /**
   * Tests editing multiple events' location.
   */
  @Test
  public void testEditMultipleEventsFrom_locationChanged() {
    IEvent e1 = new Event("Workshop", LocalDateTime.of(2024, 5,
            5, 9, 0),
            LocalDateTime.of(2024, 5, 5, 11, 0),
            "RoomA", "Intro", false);
    IEvent e2 = new Event("Workshop", LocalDateTime.of(2024, 5,
            5, 11, 30),
            LocalDateTime.of(2024, 5, 5, 12, 30),
            "RoomB", "Advanced", false);
    service.getCalendar().addEvent(e1);
    service.getCalendar().addEvent(e2);
    EditEventCommand cmd = new EditEventCommand(
            "edit events location Workshop from 2024-05-05T09:00 with \"Conference"
                    + " Hall\"",
            service, view);
    assertTrue(cmd.execute());
    List<IEvent> after = service.getCalendar().getEvents();
    for (IEvent ev : after) {
      if (ev.getSubject().equals("Workshop")) {
        assertEquals("Conference Hall", ev.getLocation());
      }
    }
  }

  /**
   * Tests editing all events' description.
   */
  @Test
  public void testEditAllEvents_descriptionChanged() {
    service.getCalendar().addEvent(
            new Event("Seminar", LocalDateTime.of(2024, 6, 1,
                    10, 0),
                    LocalDateTime.of(2024, 6, 1, 11, 0),
                    "Hall1", "", false));
    service.getCalendar().addEvent(
            new Event("Seminar", LocalDateTime.of(2024, 6, 2,
                    10, 0),
                    LocalDateTime.of(2024, 6, 2, 11, 0),
                    "Hall2", "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit events description Seminar NewDesc", service, view);
    assertTrue(cmd.execute());
    for (IEvent ev : service.getCalendar().getEvents()) {
      if (ev.getSubject().equals("Seminar")) {
        assertEquals("NewDesc", ev.getDescription());
      }
    }
  }

  /**
   * Tests editing all events with no matches.
   */
  @Test
  public void testEditAllEvents_noMatches() {
    EditEventCommand cmd = new EditEventCommand(
            "edit events location NoSuchEvent \"???\"", service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("No events found with name 'NoSuchEvent'"));
  }

  /**
   * Tests editing with invalid time format.
   */
  @Test
  public void testInvalidTimeFormat() {
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject MyEvent from BADTIME to 2024-05-01T10:00 with"
                    + " \"NewSubject\"",
            service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Invalid datetime format"));
  }

  /**
   * Tests successful edit message.
   */
  @Test
  public void testEditSingleEventRange_verifySuccessMessage() {
    service.getCalendar().addEvent(
            new Event("Standup", LocalDateTime.of(2025, 1, 1,
                    9, 0),
                    LocalDateTime.of(2025, 1, 1, 10, 0),
                    "Zoom", "Daily check-in", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject Standup from 2025-01-01T08:00 to 2025-01-01T11:00"
                    + " with \"Daily Scrum\"",
            service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("1 event(s) edited successfully"));
  }

  /**
   * Tests multiple successful edits message.
   */
  @Test
  public void testEditAllEvents_multipleVerifySuccessMessage() {
    service.getCalendar().addEvent(
            new Event("Party", LocalDateTime.of(2025, 2, 10,
                    18, 0),
                    LocalDateTime.of(2025, 2, 10, 22, 0),
                    "Home", "", false));
    service.getCalendar().addEvent(
            new Event("Party", LocalDateTime.of(2025, 3, 12,
                    18, 0),
                    LocalDateTime.of(2025, 3, 12, 22, 0),
                    "Club", "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit events description Party Let'sRock", service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("2 event(s) edited successfully"));
  }

  /**
   * Tests editing with invalid from time.
   */
  @Test
  public void testEditMultipleEventsFrom_invalidFromTime() {
    EditEventCommand cmd = new EditEventCommand(
            "edit events location Workshop from NOT_A_TIME with \"Lobby\"",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid datetime format: NOT_A_TIME"));
  }

  /**
   * Tests editing with invalid property.
   */
  @Test
  public void testEditMultipleEventsFrom_invalidProperty() {
    service.getCalendar().addEvent(
            new Event("Session", LocalDateTime.of(2025, 4, 5,
                    9, 0),
                    LocalDateTime.of(2025, 4, 5, 10, 0),
                    "RoomA", "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit events foo Session from 2025-04-05T08:00 with \"??\"", service,
            view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("Invalid property: foo"));
  }

  /**
   * Tests editing multiple events with no matches.
   */
  @Test
  public void testEditMultipleEventsFrom_noMatches() {
    EditEventCommand cmd = new EditEventCommand(
            "edit events location GhostEvent from 2025-05-01T09:00 with \"Lobby\"",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("No event found with name 'GhostEvent'"));
  }

  /**
   * Tests editing all events using name alias.
   */
  @Test
  public void testEditAllEvents_nameAlias() {
    service.getCalendar().addEvent(
            new Event("Reunion", LocalDateTime.of(2025, 8, 10,
                    15, 0),
                    LocalDateTime.of(2025, 8, 10, 18, 0),
                    "Cafeteria", "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit events name Reunion MyReunion", service, view);
    assertTrue(cmd.execute());
    List<IEvent> events = getEventsBySubject("MyReunion");
    assertEquals(1, events.size());
  }

  /**
   * Tests editing all events with invalid property.
   */
  @Test
  public void testEditAllEvents_invalidProperty() {
    service.getCalendar().addEvent(
            new Event("Task", LocalDateTime.of(2025, 9, 1,
                    10, 0),
                    LocalDateTime.of(2025, 9, 1, 12, 0),
                    "Desk", "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit events foo Task ???", service, view);
    assertFalse(cmd.execute());
    String errOutput = errContent.toString();
    assertTrue(errOutput.contains("Invalid property: foo"));
  }

  /**
   * Tests editing all events with no matches and checks message.
   */
  @Test
  public void testEditAllEvents_noMatchesCheckMessage() {
    EditEventCommand cmd = new EditEventCommand(
            "edit events subject SomeRandomEvent NewSubject", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString();
    assertTrue(output.contains("No events found with name 'SomeRandomEvent'"));
  }

  /**
   * Tests editing single event with empty name.
   */
  @Test
  public void testEditSingleEventRange_emptyEventName() {
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject \"\" from 2025-01-01T08:00 to 2025-01-01T09:00 "
                    + "with NewName", service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString().trim();
    System.err.println("Captured error output: [" + output + "]");
    assertTrue(output.contains("Event name cannot be empty"));
  }

  /**
   * Tests editing single event with time conflict.
   */
  @Test
  public void testEditSingleEventRange_timeConflict() {
    service.getCalendar().addEvent(new Event("Event1", LocalDateTime.of(2025,
            1, 1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0),
            "", "", false));
    service.getCalendar().addEvent(new Event("Event2", LocalDateTime.of(2025,
            1, 1, 10, 0),
            LocalDateTime.of(2025, 1, 1, 11, 0), "",
            "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event end Event1 from 2025-01-01T08:00 to 2025-01-01T11:00 with "
                    + "2025-01-01T11:00",
            service, view);
    assertFalse(cmd.execute());
    String output = errContent.toString().trim();
    System.err.println("Captured error output: [" + output + "]");
    assertTrue(output.contains("Editing this event would create a conflict"));
  }

  /**
   * Tests editing single event with missing keywords.
   */
  @Test
  public void testEditSingleEventRange_missingKeywords() {
    EditEventCommand cmd1 = new EditEventCommand(
            "edit event subject Event 2025-01-01T08:00 to 2025-01-01T09:00 with "
                    + "NewName", service, view);
    assertFalse(cmd1.execute());
    String output = errContent.toString().trim();
    assertTrue(output.contains("Missing 'from' keyword"));

    errContent.reset();
    EditEventCommand cmd2 = new EditEventCommand(
            "edit event subject Event from 2025-01-01T08:00 2025-01-01T09:00 with "
                    + "NewName", service, view);
    assertFalse(cmd2.execute());
    output = errContent.toString().trim();
    assertTrue(output.contains("Missing 'to' keyword"));

    errContent.reset();
    EditEventCommand cmd3 = new EditEventCommand(
            "edit event subject Event from 2025-01-01T08:00 to 2025-01-01T09:00 "
                    + "NewName", service, view);
    assertFalse(cmd3.execute());
    output = errContent.toString().trim();
    assertTrue(output.contains("Missing 'with' keyword"));
  }

  /**
   * Tests editing single event at exact boundary.
   */
  @Test
  public void testEditSingleEventRange_exactBoundary() {
    service.getCalendar().addEvent(new Event("Event", LocalDateTime.of(2025, 1,
            1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0), "",
            "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject Event from 2025-01-01T09:00 to 2025-01-01T10:00 "
                    + "with NewName",
            service, view);
    assertTrue(cmd.execute());
    String output = outContent.toString();
    assertTrue(output.contains("1 event(s) edited successfully"));
  }

  /**
   * Tests invalid command format.
   */
  @Test
  public void testInvalidCommandFormat() {
    EditEventCommand cmd = new EditEventCommand("edit", service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Invalid edit events command format"));
  }

  /**
   * Tests invalid event type.
   */
  @Test
  public void testInvalidEventType() {
    EditEventCommand cmd = new EditEventCommand("edit foo bar", service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Invalid edit events command format"));
  }

  /**
   * Tests single event range with invalid start format.
   */
  @Test
  public void testSingleEventRange_invalidStartFormat() {
    service.getCalendar().addEvent(new Event("Event", LocalDateTime.of(2024, 1,
            1, 9, 0),
            LocalDateTime.of(2024, 1, 1, 10, 0), "",
            "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event subject Event from BAD_TIME to 2024-01-01T10:00 with NewName",
            service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Invalid datetime format"));
  }

  /**
   * Tests single event range with invalid new start.
   */
  @Test
  public void testSingleEventRange_invalidNewStart() {
    service.getCalendar().addEvent(new Event("Event", LocalDateTime.of(2024, 1,
            1, 9, 0),
            LocalDateTime.of(2024, 1, 1, 10, 0), "",
            "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event start Event from 2024-01-01T08:00 to 2024-01-01T11:00 with"
                    + " BAD_TIME", service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Invalid new datetime format"));
  }

  /**
   * Tests single event range with start conflict.
   */
  @Test
  public void testSingleEventRange_startConflict() {
    service.getCalendar().addEvent(new Event("Event1", LocalDateTime.of(2024, 1,
            1, 9, 0),
            LocalDateTime.of(2024, 1, 1, 10, 0), "",
            "", false));
    service.getCalendar().addEvent(new Event("Event2", LocalDateTime.of(2024, 1,
            1, 8, 0),
            LocalDateTime.of(2024, 1, 1, 9, 0), "",
            "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event start Event1 from 2024-01-01T08:00 to 2024-01-01T11:00 "
                    + "with 2024-01-01T08:00", service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("Editing this event would create a conflict"));
  }

  /**
   * Tests single event range with end before start.
   */
  @Test
  public void testSingleEventRange_endBeforeStart() {
    service.getCalendar().addEvent(new Event("Event", LocalDateTime.of(2024, 1,
            1, 9, 0),
            LocalDateTime.of(2024, 1, 1, 10, 0), "",
            "", false));
    EditEventCommand cmd = new EditEventCommand(
            "edit event start Event from 2024-01-01T08:00 to 2024-01-01T11:00 with"
                    + " 2024-01-01T10:00", service, view);
    assertFalse(cmd.execute());
    String errors = errContent.toString();
    assertTrue(errors.contains("New end time must be after new start time"));
  }
}