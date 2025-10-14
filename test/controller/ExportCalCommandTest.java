package controller;

import model.CalendarManager;
import model.CalendarService;
import model.Event;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import view.ConsoleView;
import view.IView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import static org.junit.Assert.assertTrue;

/**
 * Tests for ExportCalCommand class.
 */
public class ExportCalCommandTest {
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
   * Cleans up after each test.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
  }

  /**
   * Tests successful calendar export.
   */
  @Test
  public void testExportCalSuccess() throws IOException {
    service.getCalendar().addEvent(new Event("Meeting", LocalDateTime.of(2025,
            1, 1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0),
            "Office", "Team sync", false));
    String filename = "test_export.csv";
    ExportCalCommand cmd = new ExportCalCommand("export cal " + filename,
            service, view);
    assertTrue(cmd.execute());

    String output = outContent.toString().trim();
    assertTrue(output.contains("Calendar exported successfully to " + filename));

    List<String> lines = Files.readAllLines(new File(filename).toPath());
    assertEquals(2, lines.size());
    assertTrue(lines.get(0).contains("Subject,Start Date,Start Time,End Date,End Time"));
    assertTrue(lines.get(1).contains("Meeting,2025-01-01,09:00:00,2025-01-01,10:00:00"
            + ",FALSE,Team sync,Office"));
    new File(filename).delete();
  }

  /**
   * Tests export with invalid format.
   */
  @Test
  public void testExportCalInvalidFormat() {
    ExportCalCommand cmd = new ExportCalCommand("export cal", service, view);
    assertFalse(cmd.execute());

    String output = errContent.toString().trim();
    assertTrue(output.contains("Invalid export cal format"));
  }

  /**
   * Tests export with non-CSV format.
   */
  @Test
  public void testExportCalNonCsvFormat() throws IOException {
    service.getCalendar().addEvent(new Event("Event", LocalDateTime.of(2025,
            1, 1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0),
            "", "", false));
    String filename = "test_non_csv.csv";
    ExportCalCommand cmd = new ExportCalCommand("export cal " + filename
            + " --format ics", service, view);
    assertTrue(cmd.execute());

    String output = outContent.toString().trim();
    assertTrue(output.contains("Calendar exported successfully to " + filename));
    assertTrue(new File(filename).exists());
    new File(filename).delete();
  }

  /**
   * Tests export with IO error.
   */
  @Test
  public void testExportCalIoError() {
    String filename = "/invalid/path/test.csv";
    ExportCalCommand cmd = new ExportCalCommand("export cal " + filename, service,
            view);
    assertFalse(cmd.execute());

    String output = errContent.toString().trim();
    assertTrue(output.contains("Failed to export calendar to " + filename));
  }

  /**
   * Tests export with no active calendar.
   */
  @Test
  public void testExportCalNoActiveCalendar() {
    CalendarService noActiveService = new CalendarService(new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    });
    ExportCalCommand cmd = new ExportCalCommand("export cal test.csv", noActiveService,
            view);
    assertFalse(cmd.execute());

    String output = errContent.toString().trim();
    assertTrue(output.contains("No active calendar selected"));
  }

  /**
   * Tests export with null fields.
   */
  @Test
  public void testExportCalWithNullFields() throws IOException {
    service.getCalendar().addEvent(new Event(null, LocalDateTime.of(2025, 1,
            1, 9, 0),
            LocalDateTime.of(2025, 1, 1, 10, 0), null,
            null, false));
    String filename = "test_null.csv";
    ExportCalCommand cmd = new ExportCalCommand("export cal " + filename, service,
            view);
    assertTrue(cmd.execute());

    List<String> lines = Files.readAllLines(new File(filename).toPath());
    assertEquals(2, lines.size());
    assertTrue(lines.get(1).contains(",2025-01-01,09:00:00,2025-01-01,10:00:00,FALSE,,"));
    new File(filename).delete();
  }
}