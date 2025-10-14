package controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import model.CalendarService;
import view.CopyEventDialog;
import view.CopyEventsBetweenDatesDialog;
import view.CopyEventsOnDateDialog;
import view.CreateEventDialog;
import view.EditEventsDialog;
import view.IView;
import view.SwingView;

/**
 * Controller for processing commands and managing calendar interactions.
 */
public class CommandController implements GUIControllerListener {
  private final CalendarService service;
  private IView view;
  private final CommandParser parser;

  /**
   * Constructs a CommandController with the given service and view.
   *
   * @param service The calendar service instance.
   * @param view    The user interface instance.
   */
  public CommandController(CalendarService service, IView view) {
    this.service = service;
    this.view = view;
    this.parser = new CommandParser(service, view);
  }

  /**
   * Processes a single command string.
   *
   * @param command The command to process.
   * @return True if successful, false otherwise.
   */
  @Override
  public boolean processCommand(String command) {
    try {
      boolean success = parser.parseAndExecute(command);
      return success;
    } catch (Exception e) {
      view.showError("Error processing command: " + e.getMessage());
      return false;
    }
  }

  /**
   * Processes multiple commands from a readable source.
   *
   * @param stopOnError Whether to stop on the first error.
   * @param readable    The source of commands.
   * @return True if all commands processed successfully, false otherwise.
   */
  public boolean processCommands(boolean stopOnError, Readable readable) {
    if (readable == null) {
      view.showError("No input source provided");
      return false;
    }
    BufferedReader reader = new BufferedReader(new InputStreamReader(
            readable instanceof InputStream ?
                    (InputStream) readable :
                    new ReadableInputStream(readable)));

    try {
      String line;
      while ((line = reader.readLine()) != null) {
        line = line.trim();

        if (line.startsWith("#") || line.isEmpty() || line.matches("\\d+\\. .+")
                || line.startsWith("Expected:")) {
          continue;
        }

        view.showInfo("Processing command: " + line);

        if ("exit".equalsIgnoreCase(line)) {
          return true;
        }

        boolean success = processCommand(line);
        if (!success && stopOnError) {
          view.showError("Encountered an error, stopping command processing");
          return false;
        }
      }
      return true;
    } catch (IOException e) {
      view.showError("Error reading input: " + e.getMessage());
      return false;
    }
  }

  /**
   * Gets the current view.
   *
   * @return The current IView instance.
   */
  public IView getView() {
    return view;
  }

  /**
   * Sets a new view and updates the parser.
   *
   * @param view The new view to set.
   */
  public void setView(IView view) {
    this.view = view;
    this.parser.setView(view);
  }

  /**
   * Gets the calendar service.
   *
   * @return The CalendarService instance.
   */
  @Override
  public CalendarService getService() {
    return service;
  }

  /**
   * Initializes the Swing view with a default calendar if none exists.
   *
   * @param view The SwingView to initialize.
   */
  public void initializeView(SwingView view) {
    if (!service.calendarExists()) {
      String defaultTimezone = ZoneId.systemDefault().toString();
      processCommand("create calendar --name Default --timezone " + defaultTimezone);
      processCommand("use calendar --name Default");
      view.refreshCalendarDropdown();
    }
    try {
      String activeCal = service.getCalendarManager().getActiveCalendarName();
      view.showCalendars(service.getCalendarManager().getAllCalendarNames(), activeCal);
    } catch (Exception e) {
      view.showCalendars(service.getCalendarManager().getAllCalendarNames(), null);
    }
  }

  /**
   * Checks if a specific time is busy in the active calendar.
   *
   * @param time The time to check.
   * @return True if the time is busy, false otherwise.
   */
  @Override
  public boolean checkStatus(LocalDateTime time) {
    if (service.getCalendar() == null) {
      throw new IllegalStateException("No active calendar selected");
    }
    return service.getCalendar().isBusy(time);
  }

  /**
   * Creates a dialog for creating an event.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CreateEventDialog instance.
   */
  @Override
  public CreateEventDialog createEventDialog(LocalDate selectedDate, String activeCalendar) {
    return new CreateEventDialog(null, this, selectedDate, activeCalendar);
  }

  /**
   * Creates a dialog for editing events.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new EditEventsDialog instance.
   */
  @Override
  public EditEventsDialog editEventsDialog(LocalDate selectedDate, String activeCalendar) {
    return new EditEventsDialog(null, this, selectedDate, activeCalendar);
  }

  /**
   * Creates a dialog for copying a single event.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CopyEventDialog instance.
   */
  @Override
  public CopyEventDialog copyEventDialog(LocalDate selectedDate, String activeCalendar) {
    return new CopyEventDialog(null, this, selectedDate, activeCalendar);
  }

  /**
   * Creates a dialog for copying events on a specific date.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CopyEventsOnDateDialog instance.
   */
  @Override
  public CopyEventsOnDateDialog copyEventsOnDateDialog(LocalDate selectedDate,
                                                       String activeCalendar) {
    return new CopyEventsOnDateDialog(null, this, selectedDate,
            activeCalendar);
  }

  /**
   * Creates a dialog for copying events between dates.
   *
   * @param selectedDate   The selected date.
   * @param activeCalendar The active calendar name.
   * @return A new CopyEventsBetweenDatesDialog instance.
   */
  @Override
  public CopyEventsBetweenDatesDialog copyEventsBetweenDatesDialog(LocalDate selectedDate,
                                                                   String activeCalendar) {
    return new CopyEventsBetweenDatesDialog(null, this, selectedDate,
            activeCalendar);
  }

  /**
   * InputStream adapter for Readable sources.
   */
  public static class ReadableInputStream extends InputStream {
    private final Readable readable;
    private final StringBuilder buffer = new StringBuilder();
    private int position = 0;

    /**
     * Constructs a ReadableInputStream from a Readable source.
     *
     * @param readable The Readable source.
     */
    public ReadableInputStream(Readable readable) {
      this.readable = readable;
    }

    /**
     * Reads the next byte from the stream.
     *
     * @return The next byte, or -1 if end of stream.
     * @throws IOException If an I/O error occurs.
     */
    @Override
    public int read() throws IOException {
      if (position >= buffer.length()) {
        buffer.setLength(0);
        position = 0;

        CharBuffer cbuf = CharBuffer.allocate(1024);
        int read = readable.read(cbuf);
        if (read <= 0) {
          return -1;
        }
        cbuf.flip();
        buffer.append(cbuf);
      }

      if (position < buffer.length()) {
        return buffer.charAt(position++);
      } else {
        return -1;
      }
    }
  }
}