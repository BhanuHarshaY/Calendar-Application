package controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import model.CalendarManager;
import model.CalendarService;
import view.ConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for CommandParser class.
 */
public class CommandParserTest {
  private CalendarService service;
  private ConsoleView view;
  private CommandParser parser;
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
    parser = new CommandParser(service, view);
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
   * Tests parsing and executing null command.
   */
  @Test
  public void testParseAndExecuteNullCommand() {
    errContent.reset();
    boolean result = parser.parseAndExecute(null);
    assertFalse(result);
    String errors = errContent.toString();
    System.err.println("Captured errors: [" + errors + "]");
    assertTrue(errors.contains("ERROR: Invalid command: [null].\nCommand cannot be null."));
  }

  /**
   * Tests parsing and executing empty command.
   */
  @Test
  public void testParseAndExecuteEmptyCommand() {
    boolean result = parser.parseAndExecute("");
    assertFalse(result);
    String errors = errContent.toString();
    System.err.println("Captured errors: [" + errors + "]");
    assertTrue(errors.contains("ERROR: Invalid command: [].\nCommand cannot be empty."));

    errContent.reset();
    result = parser.parseAndExecute("   ");
    assertFalse(result);
    errors = errContent.toString();
    assertTrue(errors.contains("ERROR: Invalid command: [].\nCommand cannot be empty."));
  }

  /**
   * Tests parsing and executing exit command.
   */
  @Test
  public void testParseAndExecuteExit() {
    boolean result = parser.parseAndExecute("exit");
    assertTrue(result);
  }

  /**
   * Tests getting create calendar command.
   */
  @Test
  public void testGetCommandCreateCalendar() {
    String command = "create calendar --name TestCal --timezone America/New_York";
    ICommand cmd = CommandParser.getCommand(command, service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof CreateCalendarCommand);
  }

  /**
   * Tests getting unrecognized command.
   */
  @Test
  public void testGetCommandUnrecognized() {
    String command = "unknown command";
    ICommand cmd = CommandParser.getCommand(command, service, view);
    assertNull(cmd);
    String errors = errContent.toString();
    assertTrue(errors.contains("ERROR: Invalid command: [unknown command]."));
  }

  /**
   * Tests parsing with no active calendar.
   */
  @Test
  public void testParseAndExecute_NoActiveCalendar() {
    errContent.reset();
    boolean result = parser.parseAndExecute("print events on 2024-04-01");
    assertFalse(result);
    String errors = errContent.toString();
    System.err.println("Captured errors: [" + errors + "]");
    assertTrue(errors.contains("ERROR: Invalid command: [print events on 2024-04-01].\nNo"
            + " active calendar selected."));
  }

  /**
   * Tests successful calendar creation.
   */
  @Test
  public void testParseAndExecute_CreateCalendarSuccess() {
    String command = "create calendar --name TestCal --timezone America/New_York";
    boolean result = parser.parseAndExecute(command);
    assertTrue(result);
  }

  /**
   * Tests successful calendar use.
   */
  @Test
  public void testParseAndExecute_UseCalendarSuccess() {
    service.createCalendar("TestCal", "America/New_York");
    String command = "use calendar --name TestCal";
    boolean result = parser.parseAndExecute(command);
    assertTrue(result);
  }

  /**
   * Tests valid command with execution failure.
   */
  @Test
  public void testParseAndExecuteValidButExecuteFails() {
    service.createCalendar("Test", "Etc/UTC");
    service.useCalendar("Test");
    boolean result = parser.parseAndExecute("create event \"title\" invalid format");
    assertFalse(result);
  }

  /**
   * Tests valid command with successful execution.
   */
  @Test
  public void testParseAndExecuteValidAndExecSucceeds() {
    boolean result = parser.parseAndExecute("list calendars");
    assertTrue(result);
    result = parser.parseAndExecute("create calendar --name MyCal --timezone Etc/UTC");
    assertTrue(result);
  }

  /**
   * Tests parsing command with unpaired quotes.
   */
  @Test
  public void testParseCommandUnpairedQuotes() {
    List<String> parts = CommandParser.parseCommand("create event \"title with space");
    assertEquals(3, parts.size());
    assertEquals("create", parts.get(0));
    assertEquals("event", parts.get(1));
    assertEquals("\"title with space", parts.get(2));
  }

  /**
   * Tests parsing command with consecutive spaces.
   */
  @Test
  public void testParseCommandConsecutiveSpaces() {
    List<String> parts = CommandParser.parseCommand("create   event  \"title\"");
    assertEquals(3, parts.size());
    assertEquals("create", parts.get(0));
    assertEquals("event", parts.get(1));
    assertEquals("\"title\"", parts.get(2));
  }

  /**
   * Tests parsing command with trailing spaces.
   */
  @Test
  public void testParseCommandTrailingSpaces() {
    List<String> parts = CommandParser.parseCommand("create event   ");
    assertEquals(2, parts.size());
    assertEquals("create", parts.get(0));
    assertEquals("event", parts.get(1));
  }

  /**
   * Tests getting edit calendar command.
   */
  @Test
  public void testGetCommandEditCalendar() {
    ICommand cmd = CommandParser.getCommand("edit calendar --name Test",
            service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof EditCalendarCommand);
  }

  /**
   * Tests getting edit event command.
   */
  @Test
  public void testGetCommandEditEvent() {
    ICommand cmd = CommandParser.getCommand("edit events from 2023-01-01",
            service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof EditEventCommand);
  }

  /**
   * Tests getting show status command.
   */
  @Test
  public void testGetCommandShowStatus() {
    ICommand cmd = CommandParser.getCommand("show status on 2023-01-01T12:00",
            service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof ShowStatusCommand);
  }

  /**
   * Tests getting export calendar command.
   */
  @Test
  public void testGetCommandExportCal() {
    ICommand cmd = CommandParser.getCommand("export cal test.csv", service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof ExportCalCommand);
  }

  /**
   * Tests getting copy event command.
   */
  @Test
  public void testGetCommandCopyEvent() {
    ICommand cmd = CommandParser.getCommand("copy event 2023-01-01", service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof CopyEventCommand);
  }

  /**
   * Tests getting create event command.
   */
  @Test
  public void testGetCommandCreateEvent() {
    ICommand cmd = CommandParser.getCommand("create event \"Test\" on 2023-01-01",
            service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof CreateEventCommand);
  }

  /**
   * Tests getting print events command.
   */
  @Test
  public void testGetCommandPrintEvents() {
    ICommand cmd = CommandParser.getCommand("print events on 2023-01-01",
            service, view);
    assertNotNull(cmd);
    assertTrue(cmd instanceof PrintEventsCommand);
  }
}