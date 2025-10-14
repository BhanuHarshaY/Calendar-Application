package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.LocalDateTime;

import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;
import view.CopyEventDialog;
import view.CopyEventsBetweenDatesDialog;
import view.CopyEventsOnDateDialog;
import view.CreateEventDialog;
import view.EditEventsDialog;
import view.IView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;


/**
 * Tests for CommandController class.
 */
public class CommandControllerTest {
  private ByteArrayOutputStream outContent;
  private ByteArrayOutputStream errContent;
  private CalendarService service;
  private ConsoleView view;
  private CommandController controller;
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
    controller = new CommandController(service, view);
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
   * Tests processing commands with null input.
   */
  @Test
  public void testProcessCommandsNullReadable() {
    boolean result = controller.processCommands(true, null);
    assertFalse(result);
    String errors = errContent.toString();
    assertTrue(errors.contains("No input source provided"));
  }

  /**
   * Tests command processing with exit command.
   */
  @Test
  public void testProcessCommandsWithExit() {
    String commands = "dummy\nexit\nanother\n";
    boolean result = controller.processCommands(false, new StringReader(commands));
    assertTrue(result);
    String output = outContent.toString();
    assertTrue(output.contains("Processing command: dummy"));
    assertFalse(output.contains("Processing command: another"));
  }

  /**
   * Tests command processing stopping on error.
   */
  @Test
  public void testProcessCommandsStopOnError() {
    String commands = "create calendar --invalid\ncmdAfter\n";
    boolean result = controller.processCommands(true, new StringReader(commands));
    assertFalse(result);
    String output = outContent.toString();
    assertFalse(output.contains("Processing command: cmdAfter"));
    String errors = errContent.toString();
    assertTrue(errors.contains("Encountered an error, stopping command processing"));
  }

  /**
   * Tests command processing continuing on error.
   */
  @Test
  public void testProcessCommandsContinueOnError() {
    String commands = "create calendar --invalid\nexit\n";
    boolean result = controller.processCommands(false, new StringReader(commands));
    assertTrue(result);
    String output = outContent.toString();
    assertTrue(output.contains("Processing command: create calendar --invalid"));
    assertTrue(output.contains("Processing command: exit"));
  }

  /**
   * Tests command processing with IO exception.
   */
  @Test
  public void testProcessCommandsIOException() {
    Readable faultyReadable = cb -> {
      throw new IOException("Simulated IO error"); };
    boolean result = controller.processCommands(false, faultyReadable);
    assertFalse(result);
    String errors = errContent.toString();
    assertTrue(errors.contains("Error reading input: Simulated IO error"));
  }

  /**
   * Tests command processing skipping ignored lines.
   */
  @Test
  public void testProcessCommandsSkipsIgnoredLines() {
    String commands = "# Comment\n\n123. Skipped\nExpected: output\nexit\n";
    boolean result = controller.processCommands(false, new StringReader(commands));
    assertTrue(result);
    String output = outContent.toString();
    assertFalse(output.contains("Processing command: #"));
    assertFalse(output.contains("Processing command: 123."));
    assertFalse(output.contains("Processing command: Expected:"));
  }

  /**
   * Tests getting the view.
   */
  @Test
  public void testGetView() {
    IView retrievedView = controller.getView();
    assertNotNull(retrievedView);
    assertEquals(view, retrievedView);
  }

  /**
   * Tests setting the view.
   */
  @Test
  public void testSetView() {
    ConsoleView newView = new ConsoleView();
    controller.setView(newView);
    assertEquals(newView, controller.getView());
  }

  /**
   * Tests getting the service.
   */
  @Test
  public void testGetService() {
    CalendarService retrievedService = controller.getService();
    assertNotNull(retrievedService);
    assertEquals(service, retrievedService);
  }

  /**
   * Tests checking status with no calendar.
   */
  @Test
  public void testCheckStatusNoCalendar() {
    Exception exception = assertThrows(IllegalStateException.class, () -> {
      controller.checkStatus(LocalDateTime.now());
    });
    assertTrue(exception.getMessage().contains("No active calendar selected"));
  }

  /**
   * Tests checking status with calendar.
   */
  @Test
  public void testCheckStatusWithCalendar() {
    service.createCalendar("Test", "UTC");
    service.useCalendar("Test");
    boolean busy = controller.checkStatus(LocalDateTime.now());
    assertFalse(busy);
  }

  /**
   * Tests creating event dialog.
   */
  @Test
  public void testCreateEventDialog() {
    LocalDate date = LocalDate.now();
    CreateEventDialog dialog = controller.createEventDialog(date, "Test");
    assertNotNull(dialog);
  }

  /**
   * Tests editing events dialog.
   */
  @Test
  public void testEditEventsDialog() {
    LocalDate date = LocalDate.now();
    EditEventsDialog dialog = controller.editEventsDialog(date, "Test");
    assertNotNull(dialog);
  }

  /**
   * Tests copying event dialog.
   */
  @Test
  public void testCopyEventDialog() {
    LocalDate date = LocalDate.now();
    CopyEventDialog dialog = controller.copyEventDialog(date, "Test");
    assertNotNull(dialog);
  }

  /**
   * Tests copying events on date dialog.
   */
  @Test
  public void testCopyEventsOnDateDialog() {
    LocalDate date = LocalDate.now();
    CopyEventsOnDateDialog dialog = controller.copyEventsOnDateDialog(date, "Test");
    assertNotNull(dialog);
  }

  /**
   * Tests copying events between dates dialog.
   */
  @Test
  public void testCopyEventsBetweenDatesDialog() {
    LocalDate date = LocalDate.now();
    CopyEventsBetweenDatesDialog dialog = controller.copyEventsBetweenDatesDialog(date,
            "Test");
    assertNotNull(dialog);
  }

  /**
   * Tests readable input stream edge cases.
   */
  @Test
  public void testReadableInputStreamEdgeCases() throws IOException {
    CommandController.ReadableInputStream emptyStream = new CommandController
            .ReadableInputStream(new StringReader(""));
    assertEquals(-1, emptyStream.read());

    String boundaryInput = "a".repeat(1024);
    CommandController.ReadableInputStream boundaryStream = new CommandController
            .ReadableInputStream(new StringReader(boundaryInput));
    for (int i = 0; i < 1024; i++) {
      assertEquals('a', boundaryStream.read());
    }
    assertEquals(-1, boundaryStream.read());

    String multiReadInput = "a".repeat(2048);
    CommandController.ReadableInputStream multiStream = new CommandController
            .ReadableInputStream(new StringReader(multiReadInput));
    byte[] buffer = new byte[2048];
    int read = multiStream.read(buffer, 0, 2048);
    assertEquals(2048, read);
    read = multiStream.read(buffer, 0, 2048);
    assertEquals(-1, read);
  }
}