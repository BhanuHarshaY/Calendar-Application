package view;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;

import model.Event;
import model.IEvent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the  class.
 */
public class ConsoleViewTest {
  private ConsoleView view;
  private ByteArrayOutputStream outContent;
  private ByteArrayOutputStream errContent;
  private PrintStream originalOut;
  private PrintStream originalErr;

  /**
   * Sets up the test environment before each test.
   */
  @Before
  public void setUp() {
    outContent = new ByteArrayOutputStream();
    errContent = new ByteArrayOutputStream();
    originalOut = System.out;
    originalErr = System.err;
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
    view = new ConsoleView();
  }

  /**
   * Restores the original system output streams after each test.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
    outContent.reset();
    errContent.reset();
  }

  /**
   * Tests showing an empty event list.
   */
  @Test
  public void testShowEventsEmpty() {
    view.showEvents(Collections.emptyList(), LocalDate.of(2024, 4, 1));
    assertTrue(outContent.toString().contains("No events on 2024-04-01"));
  }

  /**
   * Tests showing events with full details.
   */
  @Test
  public void testShowEventsWithDetails() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "Office", "Discuss project", false);
    view.showEvents(Collections.singletonList(event), LocalDate.of(2024, 4,
            1));
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2024-04-01"));
    assertTrue(output.contains("Meeting"));
    assertTrue(output.contains("Discuss project"));
    assertTrue(output.contains("Office"));
  }

  /**
   * Tests showing events with a specific timezone.
   */
  @Test
  public void testShowEventsWithTimezone() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "Office", "Project", false);
    view.showEvents(Collections.singletonList(event),
            LocalDate.of(2024, 4, 1),
            ZoneId.of("Europe/Berlin"));
    String output = outContent.toString();
    assertTrue(output.contains("Europe/Berlin"));
  }

  /**
   * Tests displaying an error message.
   */
  @Test
  public void testShowError() {
    view.showError("Test error");
    assertTrue(errContent.toString().contains("ERROR: Test error"));
  }

  /**
   * Tests displaying an info message.
   */
  @Test
  public void testShowInfo() {
    view.showInfo("Test info");
    assertTrue(outContent.toString().contains("Test info"));
  }

  /**
   * Tests showing a list of calendars with an active one.
   */
  @Test
  public void testShowCalendars() {
    java.util.Set<String> calendars = new java.util.HashSet<>(java.util.List.of("Work", "Home"));
    view.showCalendars(calendars, "Home");
    String output = outContent.toString();
    assertTrue(output.contains("* Home (active)"));
    assertTrue(output.contains("  Work"));
  }

  /**
   * Tests the command prompt display.
   */
  @Test
  public void testReadCommandPrompt() {
    String simulatedInput = "hello\n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
    ConsoleView localView = new ConsoleView();
    localView.readCommand();
    String output = outContent.toString();
    assertTrue("Should print '> ' prompt", output.contains("> "));
  }

  /**
   * Tests reading and trimming a command input.
   */
  @Test
  public void testReadCommandInput() {
    String simulatedInput = ">   test command   \n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));
    ConsoleView localView = new ConsoleView();
    String result = localView.readCommand();
    assertEquals("test command", result);
  }

  /**
   * Tests showing events without location or description.
   */
  @Test
  public void testShowEventsNoLocationNoDescription() {
    IEvent event = new Event("SilentMeeting",
            LocalDateTime.of(2025, 3, 1, 10, 0),
            LocalDateTime.of(2025, 3, 1, 11, 0),
            "", "", false);
    view.showEvents(Collections.singletonList(event), LocalDate.of(2025, 3,
            1));
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-03-01:"));
    assertFalse(output.contains("Location:"));
    assertFalse(output.contains("Description:"));
  }

  /**
   * Tests showing events with a null location and timezone.
   */
  @Test
  public void testShowEventsWithTimezoneNullLocation() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2025, 3, 1, 10, 0),
            LocalDateTime.of(2025, 3, 1, 11, 0),
            null, "Discuss project", false);
    view.showEvents(Collections.singletonList(event), LocalDate.of(2025, 3,
            1), ZoneId.of("UTC"));
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-03-01 (UTC):"));
    assertFalse(output.contains("Location:"));
    assertTrue(output.contains("Description: Discuss project"));
  }

  /**
   * Tests showing events with an empty location and timezone.
   */
  @Test
  public void testShowEventsWithTimezoneEmptyLocation() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2025, 3, 1, 10, 0),
            LocalDateTime.of(2025, 3, 1, 11, 0),
            "", "Discuss project", false);
    view.showEvents(Collections.singletonList(event), LocalDate.of(2025, 3,
            1), ZoneId.of("UTC"));
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-03-01 (UTC):"));
    assertFalse(output.contains("Location:"));
    assertTrue(output.contains("Description: Discuss project"));
  }

  /**
   * Tests showing events with a null description and timezone.
   */
  @Test
  public void testShowEventsWithTimezoneNullDescription() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2025, 3, 1, 10, 0),
            LocalDateTime.of(2025, 3, 1, 11, 0),
            "Office", null, false);
    view.showEvents(Collections.singletonList(event), LocalDate.of(2025, 3,
            1), ZoneId.of("UTC"));
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-03-01 (UTC):"));
    assertTrue(output.contains("Location: Office"));
    assertFalse(output.contains("Description:"));
  }

  /**
   * Tests showing events with an empty description and timezone.
   */
  @Test
  public void testShowEventsWithTimezoneEmptyDescription() {
    IEvent event = new Event("Meeting",
            LocalDateTime.of(2025, 3, 1, 10, 0),
            LocalDateTime.of(2025, 3, 1, 11, 0),
            "Office", "", false);
    view.showEvents(Collections.singletonList(event), LocalDate.of(2025,
            3, 1), ZoneId.of("UTC"));
    String output = outContent.toString();
    assertTrue(output.contains("Events on 2025-03-01 (UTC):"));
    assertTrue(output.contains("Location: Office"));
    assertFalse(output.contains("Description:"));
  }
}