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
 * Tests for EditCalendarCommand class.
 */
public class EditCalendarCommandTest {
  private CalendarService service;
  private ConsoleView view;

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
    service.createCalendar("Personal", "Europe/London");
  }

  /**
   * Tests editing calendar name.
   */
  @Test
  public void testEditCalendarName() {
    EditCalendarCommand cmd = new EditCalendarCommand(
            "edit calendar --name Personal --property name Private",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests editing calendar with invalid timezone.
   */
  @Test
  public void testEditCalendarInvalidTimezone() {
    EditCalendarCommand cmd = new EditCalendarCommand(
            "edit calendar --name Personal --property timezone Invalid/Zone",
            service, view);
    assertFalse(cmd.execute());
  }

  /**
   * Tests editing calendar with missing arguments.
   */
  @Test
  public void testEditCalendarMissingArguments() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for missing arguments",
              output.contains("Calendar name and property must be specified"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests editing calendar with invalid property.
   */
  @Test
  public void testEditCalendarInvalidProperty() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal --property color Blue",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for invalid property",
              output.contains("Invalid property: color"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests editing non-existent calendar.
   */
  @Test
  public void testEditCalendarNonExistentCalendar() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name NonExistent --property name NewName",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for non-existent calendar",
              output.contains("doesn't exist"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests editing calendar with name conflict.
   */
  @Test
  public void testEditCalendarNameConflict() {
    service.createCalendar("Work", "America/New_York");
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal --property name Work",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for name conflict",
              output.contains("another calendar already uses the name 'Work'"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests valid timezone update.
   */
  @Test
  public void testEditCalendarValidTimezoneUpdate() {
    EditCalendarCommand cmd = new EditCalendarCommand(
            "edit calendar --name Personal --property timezone America/New_York",
            service, view);
    assertTrue(cmd.execute());
  }

  /**
   * Tests name update message.
   */
  @Test
  public void testEditCalendarNameUpdateMessage() {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal --property name University",
              service, view);
      assertTrue(cmd.execute());
      String output = outContent.toString();
      assertTrue("Should show name update message",
              output.contains("Calendar renamed from 'Personal' to 'University'"));
    } finally {
      System.setOut(originalOut);
    }
  }

  /**
   * Tests timezone update message.
   */
  @Test
  public void testEditCalendarTimezoneUpdateMessage() {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal --property timezone Asia/Tokyo",
              service, view);
      assertTrue(cmd.execute());
      String output = outContent.toString();
      assertTrue("Should show timezone update message",
              output.contains("Calendar 'Personal' timezone updated to Asia/Tokyo"));
    } finally {
      System.setOut(originalOut);
    }
  }

  /**
   * Tests editing calendar with same name.
   */
  @Test
  public void testEditCalendarSameName() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal --property name Personal",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for same name",
              output.contains("another calendar already uses the name 'Personal'"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests editing calendar with invalid command format.
   */
  @Test
  public void testEditCalendarInvalidCommandFormat() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit --wrongformat Personal timezone America/New_York",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for invalid format",
              output.contains("Calendar name and property must be specified"));
    } finally {
      System.setErr(originalErr);
    }
  }

  /**
   * Tests editing calendar with invalid timezone format.
   */
  @Test
  public void testEditCalendarInvalidTimezoneFormat() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      EditCalendarCommand cmd = new EditCalendarCommand(
              "edit calendar --name Personal --property timezone InvalidZone",
              service, view);
      assertFalse(cmd.execute());
      String output = errContent.toString();
      assertTrue("Should show error for invalid timezone format",
              output.contains("Invalid timezone"));
    } finally {
      System.setErr(originalErr);
    }
  }
}