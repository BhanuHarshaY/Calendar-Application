package model;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the  RecurrenceRule class.
 */
public class RecurrenceRuleTest {

  /**
   * Tests generating occurrences based on a count limit.
   */
  @Test
  public void testGenerateOccurrences_countBased() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "MWF",
            5
    );

    List<IEvent> events = rule.generateOccurrences("Class", "Math",
            "Room A", true, "group1");
    assertEquals(5, events.size());
  }

  /**
   * Tests generating occurrences until a specific end date.
   */
  @Test
  public void testGenerateOccurrences_untilDate() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "TR",
            LocalDateTime.of(2024, 4, 15, 10, 0)
    );

    List<IEvent> events = rule.generateOccurrences("Meeting", "",
            "Room B", false, "group2");
    assertEquals(4, events.size());
  }

  /**
   * Tests generating occurrences with no initial weekday match.
   */
  @Test
  public void testGenerateOccurrences_noMatchingWeekday() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "R",
            2
    );

    List<IEvent> events = rule.generateOccurrences("Lecture", "", "Hall",
            false, "group3");
    assertEquals(2, events.size());
    assertEquals("2024-04-04T10:00", events.get(0).getStartDateTime().toString());
  }

  /**
   * Tests generating occurrences with an invalid weekday pattern.
   */
  @Test
  public void testGenerateOccurrences_noPossibleMatches() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "X",
            3
    );

    List<IEvent> events = rule.generateOccurrences("Invalid", "",
            "", false, "group4");
    assertTrue(events.isEmpty());
  }

  /**
   * Tests generating occurrences when the start day is not in the pattern, ensuring no
   * infinite loop.
   */
  @Test
  public void testGenerateOccurrences_startDayNotInPattern() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "W",
            2
    );

    List<IEvent> events = rule.generateOccurrences("SkipDayTest", "",
            "", false, "groupSkip");
    assertEquals("Should produce 2 events eventually, starting the first Wednesday "
                    + "after 4/1",
            2, events.size());
  }

  /**
   * Tests generating occurrences with a large count but short until date, ensuring no
   * infinite loop.
   */
  @Test
  public void testGenerateOccurrences_largeOccurrencesButShortUntil() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 9, 0),
            LocalDateTime.of(2024, 4, 1, 10, 0),
            "MTWRFSU",
            LocalDateTime.of(2024, 4, 5, 9, 0)
    );

    List<IEvent> events = rule.generateOccurrences("AllDays", "Desc",
            "", false, "groupAllDays");
    assertEquals("Should generate 5 daily occurrences from 4/1 to 4/5", 5,
            events.size());
  }

  /**
   * Tests generating exactly the specified number of occurrences.
   */
  @Test
  public void testGenerateOccurrences_exactOccurrencesBoundary() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "M",
            1
    );

    List<IEvent> events = rule.generateOccurrences("Boundary", "Test",
            "Room", true, "group5");
    assertEquals(1, events.size());
    assertEquals(LocalDateTime.of(2024, 4, 1, 10, 0),
            events.get(0).getStart());
    assertEquals("group5", events.get(0).getRecurrenceGroupId());
  }

  /**
   * Tests generating occurrences with invalid weekdays, ensuring no infinite loop.
   */
  @Test
  public void testGenerateOccurrences_invalidWeekdaysNoInfiniteLoop() {
    RecurrenceRule rule = new RecurrenceRule(
            LocalDateTime.of(2024, 4, 1, 10, 0),
            LocalDateTime.of(2024, 4, 1, 11, 0),
            "XYZ",
            10
    );

    List<IEvent> events = rule.generateOccurrences("NoLoop", "", "",
            false, "group6");
    assertTrue(events.isEmpty());
    assertNotSame(Collections.emptyList(), events);
  }
}