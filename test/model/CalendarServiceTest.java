package model;

import org.junit.Before;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for CalendarService.
 */
public class CalendarServiceTest {
  private CalendarService service;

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
  }

  /**
   * Tests checking calendar existence with no active calendar.
   */
  @Test
  public void testCalendarExists_noActiveCalendar() {
    assertFalse("No calendars yet, so calendarExists() should be false",
            service.calendarExists());
  }

  /**
   * Tests checking calendar existence with active calendar.
   */
  @Test
  public void testCalendarExists_withActiveCalendar() {
    service.createCalendar("Work", "America/New_York");
    assertTrue(service.calendarExists());
  }

  /**
   * Tests creating all-day event with conflict.
   */
  @Test
  public void testCreateAllDayEvent_conflict() {
    service.createCalendar("TestCal", "America/New_York");
    service.useCalendar("TestCal");
    assertTrue(service.createAllDayEvent("Holiday",
            LocalDate.of(2024, 5, 1),
            true, "Beach", "Vacation", true));
    assertFalse("Should fail due to conflict on 2024-05-01",
            service.createAllDayEvent("AnotherHoliday",
                    LocalDate.of(2024, 5, 1),
                    true, "Somewhere", "Conflicts with Holiday",
                    true));
  }

  /**
   * Tests creating calendar with duplicate name.
   */
  @Test
  public void testCreateCalendar_duplicateName() {
    assertTrue(service.createCalendar("Work", "America/New_York"));
    assertFalse(service.createCalendar("Work", "America/New_York"));
  }

  /**
   * Tests editing non-existent calendar.
   */
  @Test
  public void testEditCalendar_nonExistentCalendar() {
    assertFalse(service.editCalendar("NoSuchCal", "name",
            "SomeOtherName"));
  }

  /**
   * Tests editing calendar with duplicate new name.
   */
  @Test
  public void testEditCalendar_duplicateNewName() {
    service.createCalendar("CalA", "America/New_York");
    service.createCalendar("CalB", "Europe/London");
    assertFalse(service.editCalendar("CalA", "name",
            "CalB"));
  }

  /**
   * Tests editing calendar with invalid timezone.
   */
  @Test
  public void testEditCalendar_timezoneInvalid() {
    service.createCalendar("CalC", "America/New_York");
    assertFalse(service.editCalendar("CalC", "timezone",
            "Invalid/Zone"));
  }

  /**
   * Tests copying event with no active calendar.
   */
  @Test
  public void testCopyEvent_noActiveCalendar() {
    assertFalse(service.copyEvent("Meeting",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            "TargetCal",
            LocalDateTime.of(2024, 4, 1, 10, 0)));
  }

  /**
   * Tests copying event to non-existent target calendar.
   */
  @Test
  public void testCopyEvent_nonExistentTargetCalendar() {
    service.createCalendar("SourceCal", "America/New_York");
    service.useCalendar("SourceCal");
    assertTrue(service.createSingleEvent("Meeting",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            LocalDateTime.of(2024, 4, 2, 10, 0),
            true, "", "", false));
    assertFalse(service.copyEvent("Meeting",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            "NotExistCal",
            LocalDateTime.of(2024, 4, 3, 9, 0)));
  }

  /**
   * Tests copying non-existent event.
   */
  @Test
  public void testCopyEvent_nonExistentEvent() {
    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");
    service.useCalendar("SourceCal");
    assertFalse(service.copyEvent("BogusEvent",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            "TargetCal",
            LocalDateTime.of(2024, 4, 3, 9, 0)));
  }

  /**
   * Tests copying event with conflict in target calendar.
   */
  @Test
  public void testCopyEvent_conflictInTarget() {
    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");
    service.useCalendar("SourceCal");
    assertTrue(service.createSingleEvent("Meeting",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            LocalDateTime.of(2024, 4, 2, 10, 0),
            true, "", "", false));
    service.useCalendar("TargetCal");
    service.createSingleEvent("ConflictEvent",
            LocalDateTime.of(2024, 4, 3, 9, 0),
            LocalDateTime.of(2024, 4, 3, 10, 0),
            true, "", "", false);
    service.useCalendar("SourceCal");
    assertFalse(service.copyEvent("Meeting",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            "TargetCal",
            LocalDateTime.of(2024, 4, 3, 9, 0)));
  }

  /**
   * Tests copying events on date with no target calendar.
   */
  @Test
  public void testCopyEventsOnDate_noTargetCalendar() {
    service.createCalendar("SourceCal", "America/New_York");
    service.useCalendar("SourceCal");
    int copied = service.copyEventsOnDate(LocalDate.of(2024, 4, 2),
            "BadCal", LocalDate.of(2024, 4, 2));
    assertEquals(0, copied);
  }

  /**
   * Tests copying events on date with conflicts.
   */
  @Test
  public void testCopyEventsOnDate_conflicts() {
    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");
    service.useCalendar("SourceCal");
    assertTrue(service.createAllDayEvent("Holiday",
            LocalDate.of(2024, 4, 2),
            true, "", "", true));
    service.useCalendar("TargetCal");
    service.createAllDayEvent("TargetHoliday",
            LocalDate.of(2024, 4, 2),
            true, "", "", true);
    service.useCalendar("SourceCal");
    int copied = service.copyEventsOnDate(LocalDate.of(2024, 4, 2),
            "TargetCal", LocalDate.of(2024, 4, 2));
    assertEquals(0, copied);
  }

  /**
   * Tests copying events between dates with no target calendar.
   */
  @Test
  public void testCopyEventsBetweenDates_noTargetCalendar() {
    service.createCalendar("SourceCal", "America/New_York");
    service.useCalendar("SourceCal");
    int copied = service.copyEventsBetweenDates(
            LocalDate.of(2024, 4, 1),
            LocalDate.of(2024, 4, 3),
            "BadCal",
            LocalDate.of(2024, 4, 5));
    assertEquals(0, copied);
  }

  /**
   * Tests changing timezone with events.
   */
  @Test
  public void testEditCalendar_timezoneChangeWithEvents() {
    service.createCalendar("CalZ", "America/New_York");
    service.useCalendar("CalZ");
    service.createSingleEvent("Meeting",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            LocalDateTime.of(2024, 4, 2, 10, 0),
            true, "Office", "Daily", false);
    assertTrue(service.editCalendar("CalZ", "timezone",
            "Europe/London"));
    List<IEvent> events = service.getCalendar().getEvents();
    assertEquals(1, events.size());
    IEvent event = events.get(0);
    assertEquals("Meeting", event.getSubject());
    assertEquals(LocalDateTime.of(2024, 4, 2, 14, 0),
            event.getStart());
    assertEquals(LocalDateTime.of(2024, 4, 2, 15, 0),
            event.getEndDateTime());
    assertEquals("Office", event.getLocation());
    assertEquals("Daily", event.getDescription());
    assertFalse(event.isAllDay());
  }

  /**
   * Tests copying events between dates with conflict.
   */
  @Test
  public void testCopyEventsBetweenDates_conflict() {
    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");
    service.useCalendar("SourceCal");
    service.createSingleEvent("Meeting",
            LocalDateTime.of(2024, 4, 2, 9, 0),
            LocalDateTime.of(2024, 4, 2, 10, 0),
            true, "", "", false);
    service.useCalendar("TargetCal");
    service.createSingleEvent("Conflict",
            LocalDateTime.of(2024, 4, 2, 14, 0),
            LocalDateTime.of(2024, 4, 2, 16, 0),
            true, "", "", false);
    service.useCalendar("SourceCal");
    int copied = service.copyEventsBetweenDates(
            LocalDate.of(2024, 4, 1),
            LocalDate.of(2024, 4, 3),
            "TargetCal",
            LocalDate.of(2024, 4, 2));
    assertEquals(0, copied);
  }

  /**
   * Tests failing timezone change.
   */
  @Test
  public void testEditCalendar_timezoneChangeFails() {
    CalendarManager failingManager = new CalendarManager() {
      @Override
      public boolean changeCalendarTimezone(String name, String timezone) {
        return false;
      }

      @Override
      public boolean calendarExists() {
        return false;
      }
    };
    CalendarService failingService = new CalendarService(failingManager);
    failingService.createCalendar("FailTZ", "America/New_York");
    boolean result = failingService.editCalendar("FailTZ", "timezone",
            "Europe/Berlin");
    assertFalse("Timezone change forcibly fails => editCalendar should return false",
            result);
  }

  /**
   * Tests editing calendar with invalid property.
   */
  @Test
  public void testEditCalendar_invalidProperty() {
    service.createCalendar("CalProp", "America/Denver");
    boolean result = service.editCalendar("CalProp", "foo",
            "anyValue");
    assertFalse(result);
  }

  /**
   * Tests successfully copying events on date.
   */
  @Test
  public void testCopyEventsOnDate_success() {
    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");
    service.useCalendar("SourceCal");
    service.createSingleEvent("Event1",
            LocalDateTime.of(2025, 2, 10, 9, 0),
            LocalDateTime.of(2025, 2, 10, 10, 0),
            true, "", "", false);
    service.createSingleEvent("Event2",
            LocalDateTime.of(2025, 2, 10, 11, 0),
            LocalDateTime.of(2025, 2, 10, 12, 0),
            true, "", "", false);
    int copied = service.copyEventsOnDate(
            LocalDate.of(2025, 2, 10),
            "TargetCal",
            LocalDate.of(2025, 2, 10));
    assertEquals("Should copy exactly 2 events successfully", 2, copied);
    Calendar target = service.getCalendarManager().getCalendar("TargetCal");
    assertNotNull(target);
    assertEquals("Target calendar should have 2 events after copying", 2,
            target.getEvents().size());
  }

  /**
   * Tests successfully copying events between dates.
   */
  @Test
  public void testCopyEventsBetweenDates_success() {
    service.createCalendar("SourceCal", "America/New_York");
    service.createCalendar("TargetCal", "Europe/Berlin");
    service.useCalendar("SourceCal");
    service.createSingleEvent("MarchEvent1",
            LocalDateTime.of(2025, 3, 1, 9, 0),
            LocalDateTime.of(2025, 3, 1, 10, 0),
            true, "", "", false);
    service.createSingleEvent("MarchEvent2",
            LocalDateTime.of(2025, 3, 2, 14, 0),
            LocalDateTime.of(2025, 3, 2, 15, 0),
            true, "", "", false);
    int copied = service.copyEventsBetweenDates(
            LocalDate.of(2025, 3, 1),
            LocalDate.of(2025, 3, 2),
            "TargetCal",
            LocalDate.of(2025, 3, 5));
    assertEquals("Should copy exactly 2 events", 2, copied);
    Calendar target = service.getCalendarManager().getCalendar("TargetCal");
    assertNotNull(target);
    assertEquals(2, target.getEvents().size());
  }
}