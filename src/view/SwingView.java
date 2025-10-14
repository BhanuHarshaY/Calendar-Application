package view;


import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Component;
import java.awt.Insets;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.SwingConstants;
import javax.swing.JColorChooser;
import javax.swing.JScrollPane;
import javax.swing.JFileChooser;
import javax.swing.Box;


import controller.CSVImporter;
import controller.GUIControllerListener;
import model.IEvent;

/**
 * Swing-based implementation of the IView interface for calendar GUI.
 */
public class SwingView implements IView {
  public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
          .ofPattern("yyyy-MM-dd");
  public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
  public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
          .ofPattern("yyyy-MM-dd'T'HH:mm");
  public static final Color DEFAULT_CALENDAR_COLOR = new Color(100, 149, 237);
  public static final Color TODAY_HIGHLIGHT_COLOR = new Color(255, 255, 200);
  public static final Color SELECTED_HIGHLIGHT_COLOR = Color.BLUE;
  public static final Dimension BUTTON_SIZE = new Dimension(150, 30);
  public static final Dimension DIALOG_SIZE = new Dimension(450, 400);
  public static final String[] DAYS_OF_WEEK = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
  public static final String[] WEEKDAY_LABELS = {"M", "T", "W", "R", "F", "S", "U"};

  private JFrame frame;
  private final GUIControllerListener controller;
  private JPanel calendarPanel;
  private JComboBox<String> calendarDropdown;
  private JLabel monthYearLabel;
  private YearMonth currentYearMonth;
  private LocalDate selectedDate;
  private boolean isMonthView = true;
  private final Map<String, Color> calendarColors = new HashMap<>();
  private JLabel selectedDateLabel;
  private String activeCalendar;

  /**
   * Constructs a SwingView instance.
   *
   * @param controller The GUI controller listener
   */
  public SwingView(GUIControllerListener controller) {
    this.controller = controller;
    this.currentYearMonth = YearMonth.now();
    this.selectedDate = LocalDate.now();
    this.calendarColors.put("Default", DEFAULT_CALENDAR_COLOR);
    initializeGUI();
    controller.initializeView(this);
  }

  private void initializeGUI() {
    frame = new JFrame("Calendar Application");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(900, 600);
    frame.setMinimumSize(new Dimension(800, 500));

    JPanel contentPane = new JPanel(new BorderLayout(10, 10));
    contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    calendarDropdown = new JComboBox<>();
    JButton createCalendarButton = new JButton("New Calendar");
    monthYearLabel = new JLabel();
    JRadioButton monthViewButton = new JRadioButton("Month View", true);
    JRadioButton weekViewButton = new JRadioButton("Week View");
    selectedDateLabel = new JLabel("Selected: " + selectedDate.format(DATE_FORMATTER));

    contentPane.add(new TopPanelBuilder(this, monthYearLabel, calendarDropdown,
            createCalendarButton, monthViewButton, weekViewButton).build(), BorderLayout.NORTH);

    calendarPanel = new JPanel(new BorderLayout());
    JPanel dayLabels = createDayLabels();
    calendarPanel.add(dayLabels, BorderLayout.NORTH);
    JPanel daysPanel = createDaysPanel();
    calendarPanel.add(daysPanel, BorderLayout.CENTER);
    contentPane.add(calendarPanel, BorderLayout.CENTER);

    contentPane.add(new RightPanelBuilder(this, selectedDateLabel).build(),
            BorderLayout.EAST);

    frame.setContentPane(contentPane);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  private JPanel createDayLabels() {
    JPanel panel = new JPanel(new GridLayout(1, 7));
    for (String day : DAYS_OF_WEEK) {
      JLabel label = new JLabel(day, SwingConstants.CENTER);
      label.setFont(new Font("Dialog", Font.BOLD, 12));
      panel.add(label);
    }
    return panel;
  }

  private JPanel createDaysPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 7));
    return panel;
  }

  void changeMonth(int amount) {
    currentYearMonth = currentYearMonth.plusMonths(amount);
    if (!isMonthView) {
      selectedDate = currentYearMonth.atDay(1);
    }
    updateCalendarDisplay();
  }

  void changeYear(int amount) {
    currentYearMonth = currentYearMonth.plusYears(amount);
    if (!isMonthView) {
      selectedDate = currentYearMonth.atDay(1);
    }
    updateCalendarDisplay();
  }

  void changeCalendar() {
    String selected = (String) calendarDropdown.getSelectedItem();
    if (selected != null) {
      controller.processCommand("use calendar --name " + selected);
      activeCalendar = selected;
      updateCalendarDisplay();
    }
  }

  void setMonthView(boolean isMonthView) {
    this.isMonthView = isMonthView;
  }

  /**
   * Gets the currently selected date.
   *
   * @return The selected LocalDate
   */
  LocalDate getSelectedDate() {
    return selectedDate;
  }

  void setSelectedDate(LocalDate date) {
    this.selectedDate = date;
    selectedDateLabel.setText("Selected: " + selectedDate.format(DATE_FORMATTER));
  }

  void showCreateCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    JTextField nameField = new JTextField(20);
    panel.add(new JLabel("Calendar Name:"));
    panel.add(nameField);

    JComboBox<String> timezoneDropdown = new JComboBox<>();
    String[] availableTimezones = ZoneId.getAvailableZoneIds().toArray(new String[0]);
    Arrays.sort(availableTimezones);
    for (String timezone : availableTimezones) {
      timezoneDropdown.addItem(timezone);
    }
    timezoneDropdown.setSelectedItem(ZoneId.systemDefault().toString());
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneDropdown);

    JButton colorButton = new JButton("Select Color");
    final Color[] selectedColor = {DEFAULT_CALENDAR_COLOR};
    colorButton.setBackground(selectedColor[0]);
    colorButton.addActionListener(e -> {
      Color newColor = JColorChooser.showDialog(frame, "Choose Calendar Color",
              selectedColor[0]);
      if (newColor != null) {
        selectedColor[0] = newColor;
        colorButton.setBackground(newColor);
      }
    });
    panel.add(new JLabel("Calendar Color:"));
    panel.add(colorButton);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Create New Calendar",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      String name = nameField.getText().trim();
      String timezone = (String) timezoneDropdown.getSelectedItem();

      if (name.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Calendar name cannot be empty.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      boolean success = controller.processCommand("create calendar --name " + name
              + " --timezone " + timezone);
      if (success) {
        calendarColors.put(name, selectedColor[0]);
        refreshCalendarDropdown();
        controller.processCommand("use calendar --name " + name);
        activeCalendar = name;
        updateCalendarDisplay();
      }
    }
  }

  void showEditCalendarDialog() {
    try {
      if (activeCalendar == null) {
        JOptionPane.showMessageDialog(frame, "No active calendar selected.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
      JTextField nameField = new JTextField(activeCalendar, 20);
      panel.add(new JLabel("Calendar Name:"));
      panel.add(nameField);

      JComboBox<String> timezoneDropdown = new JComboBox<>();
      String[] availableTimezones = ZoneId.getAvailableZoneIds().toArray(new String[0]);
      Arrays.sort(availableTimezones);
      for (String timezone : availableTimezones) {
        timezoneDropdown.addItem(timezone);
      }
      ZoneId currentTimezone = controller.getService().getCalendarManager()
              .getActiveCalendarTimezone();
      timezoneDropdown.setSelectedItem(currentTimezone.toString());
      panel.add(new JLabel("Timezone:"));
      panel.add(timezoneDropdown);

      int result = JOptionPane.showConfirmDialog(frame, panel, "Edit Calendar",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        String newName = nameField.getText().trim();
        String newTimezone = (String) timezoneDropdown.getSelectedItem();

        if (newName.isEmpty()) {
          JOptionPane.showMessageDialog(frame, "Calendar name cannot be empty.",
                  "Error", JOptionPane.ERROR_MESSAGE);
          return;
        }

        boolean hasChanges = false;
        if (!newName.equals(activeCalendar)) {
          boolean success = controller.processCommand(
                  "edit calendar --name " + activeCalendar + " --property name " + newName);
          if (success) {
            hasChanges = true;
            activeCalendar = newName;
          }
        }
        if (!newTimezone.equals(currentTimezone.toString())) {
          boolean success = controller.processCommand(
                  "edit calendar --name " + (newName.equals(activeCalendar)
                          ? activeCalendar : newName)
                          + " --property timezone " + newTimezone);
          if (success) {
            hasChanges = true;
          }
        }

        if (hasChanges) {
          refreshCalendarDropdown();
          updateCalendarDisplay();
        } else {
          JOptionPane.showMessageDialog(frame, "No changes made to the calendar.",
                  "Information", JOptionPane.INFORMATION_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(frame, "Error editing calendar: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  void showStatus() {
    try {
      if (activeCalendar == null) {
        JOptionPane.showMessageDialog(frame, "No active calendar selected.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 5, 5, 5);
      gbc.anchor = GridBagConstraints.WEST;
      gbc.fill = GridBagConstraints.HORIZONTAL;

      JLabel dateLabel = new JLabel("Selected Date: " + selectedDate.format(DATE_FORMATTER));
      gbc.gridx = 0;
      gbc.gridy = 0;
      panel.add(dateLabel, gbc);

      JSpinner timeSpinner = new JSpinner(new SpinnerDateModel());
      JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner,
              "HH:mm");
      timeSpinner.setEditor(timeEditor);
      Calendar cal = Calendar.getInstance();
      cal.set(Calendar.HOUR_OF_DAY, 12);
      cal.set(Calendar.MINUTE, 0);
      timeSpinner.setValue(cal.getTime());
      gbc.gridx = 0;
      gbc.gridy = 1;
      panel.add(new JLabel("Time:"), gbc);
      gbc.gridx = 1;
      panel.add(timeSpinner, gbc);

      int result = JOptionPane.showConfirmDialog(frame, panel, "Check Status",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        Date selectedTime = (Date) timeSpinner.getValue();
        cal.setTime(selectedTime);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        LocalDateTime checkTime = selectedDate.atTime(hour, minute);

        boolean isBusy = controller.checkStatus(checkTime);
        String status = isBusy ? "Busy" : "Available";
        JOptionPane.showMessageDialog(frame,
                "Status at " + checkTime.format(DATE_TIME_FORMATTER) + ": " + status,
                "Status", JOptionPane.INFORMATION_MESSAGE);
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(frame, "Error checking status: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  void showCreateEventDialog() {
    CreateEventDialog dialog = controller.createEventDialog(selectedDate, activeCalendar);
    dialog.setParentFrame(frame);
    dialog.show();
    updateCalendarDisplay();
  }

  void showEditEventsDialog() {
    EditEventsDialog dialog = controller.editEventsDialog(selectedDate, activeCalendar);
    dialog.setParentFrame(frame);
    dialog.show();
    updateCalendarDisplay();
  }

  void showCopyEventDialog() {
    CopyEventDialog dialog = controller.copyEventDialog(selectedDate, activeCalendar);
    dialog.setParentFrame(frame);
    dialog.show();
    updateCalendarDisplay();
  }

  void showCopyEventsOnDateDialog() {
    CopyEventsOnDateDialog dialog = controller.copyEventsOnDateDialog(selectedDate, activeCalendar);
    dialog.setParentFrame(frame);
    dialog.show();
    updateCalendarDisplay();
  }

  void showCopyEventsBetweenDatesDialog() {
    CopyEventsBetweenDatesDialog dialog = controller.copyEventsBetweenDatesDialog(selectedDate,
            activeCalendar);
    dialog.setParentFrame(frame);
    dialog.show();
    updateCalendarDisplay();
  }

  void viewEvents() {
    try {
      if (activeCalendar == null) {
        JOptionPane.showMessageDialog(frame, "No active calendar selected.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      ZoneId timezone = controller.getService().getCalendarManager().getActiveCalendarTimezone();
      List<IEvent> events = controller.getService().getCalendar().getEventsOnDate(selectedDate);

      if (events.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "No events for "
                        + selectedDate.format(DATE_FORMATTER),
                "Events", JOptionPane.INFORMATION_MESSAGE);
        return;
      }

      JPanel panel = new JPanel();
      panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

      JLabel titleLabel = new JLabel("Events for " + selectedDate.format(DATE_FORMATTER)
              + " (" + timezone + ")");
      titleLabel.setFont(new Font("Dialog", Font.BOLD, 14));
      titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
      panel.add(titleLabel);
      panel.add(Box.createVerticalStrut(10));

      for (IEvent event : events) {
        JPanel eventPanel = new JPanel();
        eventPanel.setLayout(new BoxLayout(eventPanel, BoxLayout.Y_AXIS));
        eventPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        eventPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subjectLabel = new JLabel(event.getSubject());
        subjectLabel.setFont(new Font("Dialog", Font.BOLD, 12));
        subjectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String timeText = event.isAllDay() ? "All Day" :
                ((LocalDateTime) event.getStart()).format(TIME_FORMATTER) + " - "
                        + ((LocalDateTime) event.getEndDateTime()).format(TIME_FORMATTER);
        JLabel timeLabel = new JLabel(timeText);
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        eventPanel.add(subjectLabel);
        eventPanel.add(timeLabel);

        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
          JLabel locationLabel = new JLabel("Location: " + event.getLocation());
          locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
          eventPanel.add(locationLabel);
        }

        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
          JLabel descLabel = new JLabel("Description: " + event.getDescription());
          descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
          eventPanel.add(descLabel);
        }

        panel.add(eventPanel);
        panel.add(Box.createVerticalStrut(10));
      }

      JScrollPane scrollPane = new JScrollPane(panel);
      scrollPane.setPreferredSize(new Dimension(400, 300));

      JOptionPane.showMessageDialog(frame, scrollPane, "Events", JOptionPane.PLAIN_MESSAGE);
    } catch (Exception e) {
      JOptionPane.showMessageDialog(frame, "Error viewing events: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  void importCalendar() {
    try {
      JFileChooser fileChooser = new JFileChooser();
      fileChooser.setDialogTitle("Import Calendar");
      fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)",
              "csv"));
      int result = fileChooser.showOpenDialog(frame);
      if (result == JFileChooser.APPROVE_OPTION) {
        File file = fileChooser.getSelectedFile();
        int importedCount = CSVImporter.importFromCSV(file, controller.getService(), controller);
        if (importedCount > 0) {
          JOptionPane.showMessageDialog(frame,
                  "Successfully imported " + importedCount + " events from: "
                          + file.getAbsolutePath(),
                  "Import Successful",
                  JOptionPane.INFORMATION_MESSAGE);
          refreshCalendarDropdown();
          updateCalendarDisplay();
        } else {
          JOptionPane.showMessageDialog(frame,
                  "No events imported from the file.",
                  "Import Information",
                  JOptionPane.INFORMATION_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(frame,
              "Error importing calendar: " + e.getMessage(),
              "Import Error",
              JOptionPane.ERROR_MESSAGE);
    }
  }

  void exportCalendar() {
    try {
      if (activeCalendar == null) {
        JOptionPane.showMessageDialog(frame, "No active calendar selected.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      JFileChooser fileChooser = new JFileChooser();
      fileChooser.setDialogTitle("Export Calendar");
      fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)",
              "csv"));
      fileChooser.setSelectedFile(new File(activeCalendar + ".csv"));

      int result = fileChooser.showSaveDialog(frame);
      if (result == JFileChooser.APPROVE_OPTION) {
        File file = fileChooser.getSelectedFile();
        String path = file.getPath();
        if (!path.toLowerCase().endsWith(".csv")) {
          file = new File(path + ".csv");
        }

        boolean success = controller.processCommand("export cal " + file.getAbsolutePath());
        if (success) {
          JOptionPane.showMessageDialog(frame,
                  "Calendar exported successfully to: " + file.getAbsolutePath(),
                  "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(frame, "Error exporting calendar: " + e.getMessage(),
              "Export Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * Updates the calendar display based on current view settings.
   */
  public void updateCalendarDisplay() {
    monthYearLabel.setText(isMonthView
            ? currentYearMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())
                    + " " + currentYearMonth.getYear() :
            selectedDate.minusDays(selectedDate.getDayOfWeek().getValue() % 7)
                    .format(DATE_FORMATTER) + " - "
                    + selectedDate.minusDays(selectedDate.getDayOfWeek()
                            .getValue() % 7).plusDays(6).format(DATE_FORMATTER));

    JPanel daysPanel = (JPanel) calendarPanel.getComponent(1);
    daysPanel.removeAll();

    if (isMonthView) {
      updateMonthView(daysPanel);
    } else {
      updateWeekView(daysPanel);
    }

    calendarPanel.revalidate();
    calendarPanel.repaint();
  }

  private void updateMonthView(JPanel daysPanel) {
    LocalDate firstDay = currentYearMonth.atDay(1);
    int monthLength = currentYearMonth.lengthOfMonth();
    int firstDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;

    for (int i = 0; i < firstDayOfWeek; i++) {
      daysPanel.add(new JLabel());
    }

    for (int i = 1; i <= monthLength; i++) {
      LocalDate date = currentYearMonth.atDay(i);
      List<IEvent> events = controller.getService().getCalendar().getEventsOnDate(date);
      JPanel dayPanel = new DayPanelBuilder(this, date, calendarColors, activeCalendar,
              events).buildMonthView();
      daysPanel.add(dayPanel);
    }
  }

  private void updateWeekView(JPanel daysPanel) {
    LocalDate startOfWeek = selectedDate.minusDays(selectedDate.getDayOfWeek()
            .getValue() % 7);
    for (int i = 0; i < 7; i++) {
      LocalDate date = startOfWeek.plusDays(i);
      List<IEvent> events = controller.getService().getCalendar().getEventsOnDate(date);
      JPanel dayPanel = new DayPanelBuilder(this, date, calendarColors, activeCalendar,
              events).buildWeekView();
      daysPanel.add(dayPanel);
    }
  }

  /**
   * Refreshes the calendar dropdown with available calendars.
   */
  public void refreshCalendarDropdown() {
    calendarDropdown.removeAllItems();
    Set<String> calendarNames = controller.getService().getCalendarManager().getAllCalendarNames();
    for (String name : calendarNames) {
      calendarDropdown.addItem(name);
    }

    try {
      activeCalendar = controller.getService().getCalendarManager().getActiveCalendarName();
      if (activeCalendar != null) {
        calendarDropdown.setSelectedItem(activeCalendar);
      }
    } catch (Exception e) {
      activeCalendar = null;
    }
  }

  /**
   * Reads a command from the user input.
   *
   * @return The command string (null for GUI)
   */
  @Override
  public String readCommand() {
    return null;
  }

  /**
   * Displays events for a specific date.
   *
   * @param events The list of events
   * @param date   The date for the events
   */
  @Override
  public void showEvents(List<IEvent> events, LocalDate date) {
    updateCalendarDisplay();
  }

  /**
   * Displays events for a specific date with timezone.
   *
   * @param events   The list of events
   * @param date     The date for the events
   * @param timezone The timezone
   */
  @Override
  public void showEvents(List<IEvent> events, LocalDate date, ZoneId timezone) {
    updateCalendarDisplay();
  }

  /**
   * Displays an error message to the user.
   *
   * @param message The error message
   */
  @Override
  public void showError(String message) {
    JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Displays an informational message to the user.
   *
   * @param message The info message
   */
  @Override
  public void showInfo(String message) {
    if (message.contains("successfully") || message.contains("now using")
            || message.contains("created") || message.contains("renamed")) {
      JOptionPane.showMessageDialog(frame, message, "Information",
              JOptionPane.INFORMATION_MESSAGE);
    }
    updateCalendarDisplay();
  }

  /**
   * Displays all available calendars.
   *
   * @param calendarNames  The names of all calendars
   * @param activeCalendar The active calendar name
   */
  @Override
  public void showCalendars(Set<String> calendarNames, String activeCalendar) {
    this.activeCalendar = activeCalendar;
    refreshCalendarDropdown();
  }
}