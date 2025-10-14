package model;

import org.junit.Before;
import org.junit.Test;
import java.time.ZoneId;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;


/**
 * Tests for CalendarManager.
 */
public class CalendarManagerTest {
  private CalendarManager manager;

  /**
   * Sets up test environment before each test.
   */
  @Before
  public void setUp() {
    manager = new CalendarManager() {
      @Override
      public boolean calendarExists() {
        return false;
      }
    };
  }

  /**
   * Tests getting timezone of an existing calendar.
   */
  @Test
  public void testGetCalendarTimezone_existingCalendar() {
    assertTrue(manager.createCalendar("CalA", "Europe/Berlin"));
    ZoneId tz = manager.getCalendarTimezone("CalA");
    assertEquals("Europe/Berlin", tz.getId());
  }

  /**
   * Tests getting timezone of active calendar.
   */
  @Test
  public void testGetCalendarTimezone_activeCalendar() {
    manager.createCalendar("CalB", "America/Los_Angeles");
    manager.setActiveCalendar("CalB");
    ZoneId activeTz = manager.getActiveCalendarTimezone();
    assertEquals("America/Los_Angeles", activeTz.getId());
  }

  /**
   * Tests renaming active calendar.
   */
  @Test
  public void testRenameCalendar_activeCalendar() {
    manager.createCalendar("OldName", "America/New_York");
    manager.setActiveCalendar("OldName");
    assertTrue(manager.renameCalendar("OldName", "NewName"));
    assertEquals("NewName", manager.getActiveCalendarName());
    assertNull(manager.getCalendar("OldName"));
    assertNotNull(manager.getCalendar("NewName"));
  }

  /**
   * Tests renaming non-active calendar.
   */
  @Test
  public void testRenameCalendar_nonActive() {
    manager.createCalendar("CalX", "America/New_York");
    manager.createCalendar("CalY", "Asia/Tokyo");
    manager.setActiveCalendar("CalY");
    assertTrue(manager.renameCalendar("CalX", "CalZ"));
    assertEquals("CalY", manager.getActiveCalendarName());
    assertFalse(manager.renameCalendar("NoSuchCal", "RandomCal"));
    assertFalse(manager.renameCalendar("CalZ", "CalY"));
  }

  /**
   * Tests changing calendar timezone successfully.
   */
  @Test
  public void testChangeCalendarTimezone_success() {
    manager.createCalendar("CalC", "America/New_York");
    assertTrue(manager.changeCalendarTimezone("CalC", "Europe/Paris"));
    assertEquals("Europe/Paris", manager.getCalendarTimezone("CalC").getId());
  }

  /**
   * Tests changing timezone of non-existent calendar.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testChangeCalendarTimezone_nonExistentCalendar() {
    manager.changeCalendarTimezone("NonExistent", "Europe/Paris");
  }

  /**
   * Tests changing timezone with invalid zone.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testChangeCalendarTimezone_invalidZone() {
    manager.createCalendar("CalD", "Asia/Tokyo");
    manager.changeCalendarTimezone("CalD", "Invalid/Zone");
  }

  /**
   * Tests renaming non-active calendar doesn't change active calendar.
   */
  @Test
  public void testRenameCalendar_notActive_doesntChangeActive() {
    manager.createCalendar("A", "UTC");
    manager.createCalendar("B", "UTC");
    manager.setActiveCalendar("B");
    assertTrue(manager.renameCalendar("A", "C"));
    assertEquals("B", manager.getActiveCalendarName());
  }

  /**
   * Tests setting active calendar successfully.
   */
  @Test
  public void testSetActiveCalendar_success() {
    manager.createCalendar("TestCal", "UTC");
    boolean result = manager.setActiveCalendar("TestCal");
    assertTrue(result);
    assertEquals("TestCal", manager.getActiveCalendarName());
  }

  /**
   * Tests setting non-existent calendar as active.
   */
  @Test
  public void testSetActiveCalendar_nonExistent() {
    boolean result = manager.setActiveCalendar("NonExistent");
    assertFalse(result);
    assertNull(manager.getActiveCalendarName());
  }

  /**
   * Tests getting non-existent calendar.
   */
  @Test
  public void testGetCalendar_nonExistent() {
    Calendar cal = manager.getCalendar("NonExistent");
    assertNull(cal);
  }

  /**
   * Tests checking if calendar exists.
   */
  @Test
  public void testCalendarExists() {
    assertFalse(manager.calendarExists("TestCal"));
    manager.createCalendar("TestCal", "UTC");
    assertTrue(manager.calendarExists("TestCal"));
  }

  /**
   * Tests renaming calendar when no active calendar is set.
   */
  @Test
  public void testRenameCalendar_noActiveCalendar() {
    manager.createCalendar("OldName", "UTC");
    assertEquals("OldName", manager.getActiveCalendarName());
    assertTrue(manager.renameCalendar("OldName", "NewName"));
    assertEquals("NewName", manager.getActiveCalendarName());
    assertNotNull(manager.getCalendar("NewName"));
    assertNull(manager.getCalendar("OldName"));
  }
}