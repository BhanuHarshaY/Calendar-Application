package model;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link Event} class.
 */
public class EventTest {
  private Event event;

  /**
   * Sets up a default event instance before each test.
   */
  @Before
  public void setUp() {
    event = new Event("Test Event",
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "Initial Location",
            "Initial Description",
            false);
  }

  /**
   * Tests setting and getting the end time of an event.
   */
  @Test
  public void testSetAndGetEnd() {
    LocalDateTime newEnd = LocalDateTime.of(2024, 4, 1, 12, 0);
    event.setEnd(newEnd);
    assertEquals("End time should match the newly set value",
            newEnd, event.getEnd());
  }

  /**
   * Tests toggling and checking the all-day status of an event.
   */
  @Test
  public void testIsAllDay() {
    assertFalse("Default is not all-day", event.isAllDay());
    event.setAllDay(true);
    assertTrue("Should be all-day now", event.isAllDay());
    event.setAllDay(false);
    assertFalse("Should be not all-day again", event.isAllDay());
  }

  /**
   * Tests setting and getting the recurrence group ID of an event.
   */
  @Test
  public void testRecurrenceGroupId() {
    assertEquals("", event.getRecurrenceGroupId());
    event.setRecurrenceGroupId("Group123");
    assertEquals("Group123", event.getRecurrenceGroupId());
  }

  /**
   * Tests setting and getting the start datetime, ensuring it is never null.
   */
  @Test
  public void testGetStartDateTimeNotNull() {
    LocalDateTime start = LocalDateTime.of(2024, 4, 2, 8, 30);
    event.setStart(start);
    assertNotNull("StartDateTime should never be null", event.getStartDateTime());
    assertEquals(start, event.getStartDateTime());
  }
}