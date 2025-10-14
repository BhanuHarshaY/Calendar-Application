package controller;

import model.CalendarService;
import model.CalendarManager;
import view.CopyEventDialog;
import view.CopyEventsBetweenDatesDialog;
import view.CopyEventsOnDateDialog;
import view.CreateEventDialog;
import view.EditEventsDialog;
import view.SwingView;

import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

/**
 * Tests for CSVImporter class.
 */
public class CSVImporterTest {
  private CalendarService service;
  private GUIControllerListener mockController;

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
    mockController = new GUIControllerListener() {
      @Override
      public void initializeView(SwingView view) {
        //
      }

      @Override
      public boolean processCommand(String command) {
        return command != null && !command.isEmpty();
      }

      @Override
      public CalendarService getService() {
        return null;
      }

      @Override
      public CreateEventDialog createEventDialog(LocalDate selectedDate, String activeCalendar) {
        return null;
      }

      @Override
      public EditEventsDialog editEventsDialog(LocalDate selectedDate, String activeCalendar) {
        return null;
      }

      @Override
      public CopyEventDialog copyEventDialog(LocalDate selectedDate, String activeCalendar) {
        return null;
      }

      @Override
      public CopyEventsOnDateDialog copyEventsOnDateDialog(LocalDate selectedDate,
                                                           String activeCalendar) {
        return null;
      }

      @Override
      public CopyEventsBetweenDatesDialog copyEventsBetweenDatesDialog(LocalDate selectedDate,
                                                                       String activeCalendar) {
        return null;
      }

      @Override
      public boolean checkStatus(LocalDateTime time) {
        return false;
      }
    };
  }

  /**
   * Tests importing from empty CSV file.
   */
  @Test
  public void testImportFromCSV_EmptyFile() throws IOException {
    File file = createTempCSVFile("");
    try {
      CSVImporter.importFromCSV(file, service, mockController);
      fail("Expected IOException for empty file");
    } catch (IOException e) {
      assertEquals("Empty CSV file", e.getMessage());
    } finally {
      file.delete();
    }
  }

  /**
   * Tests importing CSV with invalid header.
   */
  @Test
  public void testImportFromCSV_InvalidHeader() throws IOException {
    File file = createTempCSVFile("Invalid,Header");
    try {
      CSVImporter.importFromCSV(file, service, mockController);
      fail("Expected IOException for invalid header");
    } catch (IOException e) {
      assertEquals("Invalid CSV format: Missing required columns (Subject, Start Date)",
              e.getMessage());
    } finally {
      file.delete();
    }
  }

  /**
   * Tests importing valid time event from CSV.
   */
  @Test
  public void testImportFromCSV_ValidTimeEvent() throws IOException {
    File file = createTempCSVFile(
            "Subject,Start Date,Start Time,End Date,End Time,All Day Event,Description,"
                    + "Location\n"
                    + "Meeting,2025-01-01,09:00:00,2025-01-01,10:00:00,FALSE,Team meeting,Room1"
    );
    int count = CSVImporter.importFromCSV(file, service, mockController);
    assertEquals(1, count);
    file.delete();
  }

  /**
   * Tests importing CSV with error in line.
   */
  @Test
  public void testImportFromCSV_ErrorInLine() throws IOException {
    File file = createTempCSVFile(
            "Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
                    + "Description,Location\n"
                    + "Meeting,2025-01-01,09:00:00,2025-01-01,10:00:00,FALSE,Team meeting,Room1\n"
                    + ",invalid,date,,,,"
    );
    int count = CSVImporter.importFromCSV(file, service, mockController);
    assertEquals(1, count);
    file.delete();
  }

  /**
   * Tests parsing CSV line with quoted values.
   */
  @Test
  public void testParseCSVLine_QuotedValues() {
    String line = "\"Subject, with comma\",2025-01-01,\"09:00:00\"";
    String[] values = CSVImporter.parseCSVLine(line);
    assertEquals(3, values.length);
    assertEquals("Subject, with comma", values[0]);
    assertEquals("2025-01-01", values[1]);
    assertEquals("09:00:00", values[2]);
  }

  /**
   * Tests parsing CSV line with unquoted values.
   */
  @Test
  public void testParseCSVLine_UnquotedValues() {
    String line = "Subject,2025-01-01,09:00:00";
    String[] values = CSVImporter.parseCSVLine(line);
    assertEquals(3, values.length);
    assertEquals("Subject", values[0]);
    assertEquals("2025-01-01", values[1]);
    assertEquals("09:00:00", values[2]);
  }

  /**
   * Tests building command from CSV with missing fields.
   */
  @Test
  public void testBuildCommandFromCSV_MissingRequiredFields() {
    String[] headers = {"Subject", "Start Date"};
    String[] values = {"Meeting"};
    String command = CSVImporter.buildCommandFromCSV(values, headers);
    assertNull(command);
  }

  /**
   * Tests building command for all-day event from CSV.
   */
  @Test
  public void testBuildCommandFromCSV_AllDayEvent() {
    String[] headers = {"Subject", "Start Date", "All Day Event", "Description", "Location"};
    String[] values = {"Meeting", "2025-01-01", "TRUE", "Team meeting", "Room1"};
    String command = CSVImporter.buildCommandFromCSV(values, headers);
    assertEquals("create event \"Meeting\" on 2025-01-01 with location \"Room1\" "
            + "with description \"Team meeting\"", command);
  }

  /**
   * Tests building command for time event without end from CSV.
   */
  @Test
  public void testBuildCommandFromCSV_TimeEventNoEnd() {
    String[] headers = {"Subject", "Start Date", "Start Time"};
    String[] values = {"Meeting", "2025-01-01", "09:00:00"};
    String command = CSVImporter.buildCommandFromCSV(values, headers);
    assertEquals("create event \"Meeting\" from 2025-01-01T09:00 to 2025-01-01T10:00",
            command);
  }

  /**
   * Tests parsing standard datetime format.
   */
  @Test
  public void testParseDateTime_StandardFormat() {
    LocalDateTime dt = CSVImporter.parseDateTime("2025-01-01", "09:00:00");
    assertEquals(LocalDateTime.of(2025, 1, 1, 9, 0), dt);
  }

  /**
   * Tests parsing datetime without time.
   */
  @Test
  public void testParseDateTime_NoTime() {
    LocalDateTime dt = CSVImporter.parseDateTime("2025-01-01", null);
    assertEquals(LocalDateTime.of(2025, 1, 1, 0, 0), dt);
  }

  /**
   * Tests parsing alternate datetime format.
   */
  @Test
  public void testParseDateTime_AlternateFormat() {
    LocalDateTime dt = CSVImporter.parseDateTime("01/01/2025", "09:00");
    assertEquals(LocalDateTime.of(2025, 1, 1, 9, 0), dt);
  }

  /**
   * Creates temporary CSV file for testing.
   */
  private File createTempCSVFile(String content) throws IOException {
    File file = File.createTempFile("test", ".csv");
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(content);
    }
    return file;
  }
}