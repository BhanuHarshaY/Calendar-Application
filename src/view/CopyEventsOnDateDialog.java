package view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.JLabel;

import javax.swing.JFormattedTextField;

import controller.GUIControllerListener;
import model.IEvent;

/**
 * Dialog for copying events on a specific date to another calendar.
 */
public class CopyEventsOnDateDialog {
  private final GUIControllerListener controller;
  private final LocalDate selectedDate;
  private final String activeCalendar;
  private JFrame parentFrame;

  /**
   * Constructs a CopyEventsOnDateDialog instance.
   *
   * @param parentFrame    The parent JFrame
   * @param controller     The GUI controller listener
   * @param selectedDate   The selected date
   * @param activeCalendar The active calendar name
   */
  public CopyEventsOnDateDialog(JFrame parentFrame, GUIControllerListener controller,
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
   * Displays the copy events on date dialog.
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

      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 5, 5, 5);
      gbc.anchor = GridBagConstraints.WEST;
      gbc.fill = GridBagConstraints.HORIZONTAL;

      Set<String> allCalendars = controller.getService().getCalendarManager()
              .getAllCalendarNames();
      List<String> targetCalendars = allCalendars.stream().collect(Collectors.toList());
      if (targetCalendars.isEmpty()) {
        JOptionPane.showMessageDialog(parentFrame, "No other calendars available "
                        + "to copy to.",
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

      int result = JOptionPane.showConfirmDialog(parentFrame, panel, "Copy Events on Date",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        String targetCalendar = (String) targetCalendarDropdown.getSelectedItem();
        LocalDate targetDate = LocalDate.parse(targetDateField.getValue().toString(),
                SwingView.DATE_FORMATTER);

        String command = String.format("copy events on %s --target %s to %s",
                selectedDate.format(SwingView.DATE_FORMATTER),
                targetCalendar,
                targetDate.format(SwingView.DATE_FORMATTER));

        boolean success = controller.processCommand(command);
        if (success) {
          JOptionPane.showMessageDialog(parentFrame, "Events copied successfully.",
                  "Success", JOptionPane.INFORMATION_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(parentFrame, "Error copying events: "
                      + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }
}