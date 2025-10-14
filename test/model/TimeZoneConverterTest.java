package model;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the TimeZoneConverter class.
 */
public class TimeZoneConverterTest {

  /**
   * Tests converting a datetime within the same timezone.
   */
  @Test
  public void testConvertDateTime_sameZone() {
    LocalDateTime time = LocalDateTime.of(2024, 4, 1, 10, 0);
    ZoneId zone = ZoneId.of("America/New_York");
    LocalDateTime result = TimeZoneConverter.convertDateTime(time, zone, zone);
    assertEquals(time, result);
  }

  /**
   * Tests converting a datetime between different timezones.
   */
  @Test
  public void testConvertDateTime_differentZones() {
    LocalDateTime nyTime = LocalDateTime.of(2024, 4, 1, 10,
            0);
    ZoneId nyZone = ZoneId.of("America/New_York");
    ZoneId berlinZone = ZoneId.of("Europe/Berlin");

    LocalDateTime convertedTime = TimeZoneConverter.convertDateTime(nyTime, nyZone, berlinZone);
    assertEquals(LocalDateTime.of(2024, 4, 1, 16, 0),
            convertedTime);
  }

  /**
   * Tests parsing a datetime string with time included.
   */
  @Test
  public void testParseDateTime_withTime() {
    String dateTimeStr = "2024-04-01T15:30";
    LocalDateTime result = TimeZoneConverter.parseDateTime(dateTimeStr);
    assertEquals(LocalDateTime.of(2024, 4, 1, 15, 30), result);
  }

  /**
   * Tests parsing a date-only string into a datetime.
   */
  @Test
  public void testParseDateTime_dateOnly() {
    String dateStr = "2024-04-01";
    LocalDateTime result = TimeZoneConverter.parseDateTime(dateStr);
    assertEquals(LocalDateTime.of(2024, 4, 1, 0, 0), result);
  }

  /**
   * Tests parsing an invalid datetime string, expecting an exception.
   */
  @Test(expected = DateTimeParseException.class)
  public void testParseDateTime_invalidFormat() {
    TimeZoneConverter.parseDateTime("invalid-date");
  }

  /**
   * Tests parsing a valid date string.
   */
  @Test
  public void testParseDate_valid() {
    String dateStr = "2024-04-01";
    LocalDate result = TimeZoneConverter.parseDate(dateStr);
    assertEquals(LocalDate.of(2024, 4, 1), result);
  }

  /**
   * Tests parsing an invalid date string, expecting an exception.
   */
  @Test(expected = DateTimeParseException.class)
  public void testParseDate_invalid() {
    TimeZoneConverter.parseDate("bad-date");
  }

  /**
   * Tests validation of a valid timezone identifier.
   */
  @Test
  public void testIsValidTimezone_valid() {
    assertTrue(TimeZoneConverter.isValidTimezone("Europe/Berlin"));
  }

  /**
   * Tests validation of an invalid timezone identifier.
   */
  @Test
  public void testIsValidTimezone_invalid() {
    assertFalse(TimeZoneConverter.isValidTimezone("Invalid/Zone"));
  }

  /**
   * Tests retrieval of available timezone identifiers.
   */
  @Test
  public void testGetAvailableTimezones() {
    String[] zones = TimeZoneConverter.getAvailableTimezones();
    assertTrue(zones.length > 0);
    assertTrue(java.util.Arrays.asList(zones).contains("Europe/Berlin"));
  }
}