package view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.JFormattedTextField;

import controller.GUIControllerListener;
import model.IEvent;

/**
 * Dialog for copying a single event to another calendar or date.
 */
public class CopyEventDialog {
  private final GUIControllerListener controller;
  private final LocalDate selectedDate;
  private final String activeCalendar;
  private JFrame parentFrame;

  /**
   * Constructs a CopyEventDialog instance.
   *
   * @param parentFrame    The parent JFrame
   * @param controller     The GUI controller listener
   * @param selectedDate   The selected date
   * @param activeCalendar The active calendar name
   */
  public CopyEventDialog(JFrame parentFrame, GUIControllerListener controller,
                         LocalDate selectedDate, String activeCalendar) {
    this.parentFrame = parentFrame;
    this.controller = controller;
    this.selectedDate = selectedDate;
    this.activeCalendar = activeCalendar;
  }

  /**
   * Sets the parent frame for the dialog.
   *
   * @param parentFrame The new parent JFrame
   */
  public void setParentFrame(JFrame parentFrame) {
    this.parentFrame = parentFrame;
  }

  /**
   * Displays the copy event dialog.
   */
  public void show() {
    try {
      if (activeCalendar == null) {
        JOptionPane.showMessageDialog(parentFrame, "No active calendar selected.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      List<IEvent> events = controller.getService().getCalendar().getEventsOnDate(selectedDate);
      if (events.isEmpty()) {
        JOptionPane.showMessageDialog(parentFrame,
                "No events to copy on " + selectedDate.format(SwingView.DATE_FORMATTER),
                "No Events", JOptionPane.INFORMATION_MESSAGE);
        return;
      }

      String[] eventNames = events.stream().map(IEvent::getSubject).toArray(String[]::new);
      String selectedEventName = (String) JOptionPane.showInputDialog(
              parentFrame,
              "Select an event to copy:",
              "Copy Event",
              JOptionPane.PLAIN_MESSAGE,
              null,
              eventNames,
              eventNames[0]
      );

      if (selectedEventName == null) {
        return;
      }

      IEvent eventToCopy = events.stream()
              .filter(e -> e.getSubject().equals(selectedEventName))
              .findFirst()
              .orElse(null);

      if (eventToCopy == null) {
        JOptionPane.showMessageDialog(parentFrame, "Selected event not found.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 5, 5, 5);
      gbc.anchor = GridBagConstraints.WEST;
      gbc.fill = GridBagConstraints.HORIZONTAL;

      Set<String> allCalendars = controller.getService().getCalendarManager().getAllCalendarNames();
      List<String> targetCalendars = allCalendars.stream().collect(Collectors.toList());

      if (targetCalendars.isEmpty()) {
        JOptionPane.showMessageDialog(parentFrame, "No other calendars available"
                        + " to copy to.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      JComboBox<String> targetCalendarDropdown = new JComboBox<>(
              targetCalendars.toArray(new String[0]));
      gbc.gridx = 0;
      gbc.gridy = 0;
      panel.add(new JLabel("Target Calendar:"), gbc);
      gbc.gridx = 1;
      panel.add(targetCalendarDropdown, gbc);

      JFormattedTextField targetDateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      targetDateField.setValue(selectedDate);
      gbc.gridx = 0;
      gbc.gridy = 1;
      panel.add(new JLabel("Target Date:"), gbc);
      gbc.gridx = 1;
      panel.add(targetDateField, gbc);

      JSpinner targetTimeSpinner = new JSpinner(new SpinnerDateModel());
      JSpinner.DateEditor targetTimeEditor = new JSpinner.DateEditor(targetTimeSpinner,
              "HH:mm");
      targetTimeSpinner.setEditor(targetTimeEditor);
      LocalDateTime eventStart = (LocalDateTime) eventToCopy.getStart();
      Calendar cal = Calendar.getInstance();
      cal.set(Calendar.HOUR_OF_DAY, eventStart.getHour());
      cal.set(Calendar.MINUTE, eventStart.getMinute());
      targetTimeSpinner.setValue(cal.getTime());
      targetTimeSpinner.setEnabled(!eventToCopy.isAllDay());

      gbc.gridx = 0;
      gbc.gridy = 2;
      panel.add(new JLabel("Target Time:"), gbc);
      gbc.gridx = 1;
      panel.add(targetTimeSpinner, gbc);

      int result = JOptionPane.showConfirmDialog(parentFrame, panel, "Copy Event",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        String targetCalendar = (String) targetCalendarDropdown.getSelectedItem();
        LocalDate targetDate = LocalDate.parse(targetDateField.getValue().toString(),
                SwingView.DATE_FORMATTER);
        Date targetTime = (Date) targetTimeSpinner.getValue();
        cal.setTime(targetTime);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        LocalDateTime targetDateTime = targetDate.atTime(hour, minute);

        String command = String.format("copy event \"%s\" on %s --target %s to %s",
                eventToCopy.getSubject(),
                ((LocalDateTime) eventToCopy.getStart()).format(SwingView.DATE_TIME_FORMATTER),
                targetCalendar,
                targetDateTime.format(SwingView.DATE_TIME_FORMATTER));

        boolean success = controller.processCommand(command);
        if (success) {
          JOptionPane.showMessageDialog(parentFrame, "Event copied successfully.",
                  "Success", JOptionPane.INFORMATION_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(parentFrame, "Error copying event: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }
}