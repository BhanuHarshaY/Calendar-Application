package model;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link Calendar} class.
 */
public class CalendarTest {

  private Calendar calendar;

  /**
   * Sets up a calendar with two events before each test.
   */
  @Before
  public void setUp() {
    calendar = new Calendar();

    Event event1 = new Event("Meeting",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "Office", "Discuss Q2 plan", false);

    Event event2 = new Event("Workshop",
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 12, 0),
            "Main Hall", "Tech training", false);

    calendar.addEvent(event1);
    calendar.addEvent(event2);
  }

  /**
   * Tests retrieving events between specified dates.
   */
  @Test
  public void testGetEventsBetweenDates() {
    LocalDate start = LocalDate.of(2024, 4, 1);
    LocalDate end = LocalDate.of(2024, 4, 1);

    var dayEvents = calendar.getEventsBetweenDates(start, end);
    assertEquals("Both events should be returned for that day", 2,
            dayEvents.size());

    start = LocalDate.of(2024, 4, 2);
    end = LocalDate.of(2024, 4, 2);
    assertTrue("No events on 2024-04-02", calendar.getEventsBetweenDates(start, end)
            .isEmpty());
  }

  /**
   * Tests checking if the calendar is busy at an event's start time.
   */
  @Test
  public void testIsBusy_exactlyAtEventStart() {
    assertTrue(calendar.isBusy(LocalDateTime.of(2024, 4, 1,
            9, 0)));
  }

  /**
   * Tests checking if the calendar is busy at an event's end time with another event starting.
   */
  @Test
  public void testIsBusy_exactlyAtEventEnd() {
    LocalDateTime checkTime = LocalDateTime.of(2024, 4,
            1, 10, 0);
    assertTrue("Should be busy because event2 starts at exactly 10:00",
            calendar.isBusy(checkTime));
  }

  /**
   * Tests retrieving events on a date with an event spanning midnight.
   */
  @Test
  public void testGetEventsOnDate_spanningMidnight() {
    Event event3 = new Event("Overnight",
            LocalDateTime.of(2024, 4, 1, 23, 0),
            LocalDateTime.of(2024, 4, 2, 1, 0),
            "Night Hall", "", false);
    calendar.addEvent(event3);

    var eventsOnApril1 = calendar.getEventsOnDate(LocalDate.of(2024, 4, 1));
    var eventsOnApril2 = calendar.getEventsOnDate(LocalDate.of(2024, 4, 2));

    assertTrue(eventsOnApril1.contains(event3));
    assertFalse(eventsOnApril2.contains(event3));
  }
}