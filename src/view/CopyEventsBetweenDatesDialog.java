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

/**
 * Dialog for copying events between date ranges to another calendar.
 */
public class CopyEventsBetweenDatesDialog {
  private final GUIControllerListener controller;
  private final LocalDate selectedDate;
  private final String activeCalendar;
  private JFrame parentFrame;

  /**
   * Constructs a CopyEventsBetweenDatesDialog instance.
   *
   * @param parentFrame    The parent JFrame
   * @param controller     The GUI controller listener
   * @param selectedDate   The selected date
   * @param activeCalendar The active calendar name
   */
  public CopyEventsBetweenDatesDialog(JFrame parentFrame, GUIControllerListener controller,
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
   * Displays the copy events between dates dialog.
   */
  public void show() {
    try {
      if (activeCalendar == null) {
        JOptionPane.showMessageDialog(parentFrame, "No active calendar selected.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 5, 5, 5);
      gbc.anchor = GridBagConstraints.WEST;
      gbc.fill = GridBagConstraints.HORIZONTAL;

      JFormattedTextField startDateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      startDateField.setValue(selectedDate);
      gbc.gridx = 0;
      gbc.gridy = 0;
      panel.add(new JLabel("Start Date:"), gbc);
      gbc.gridx = 1;
      panel.add(startDateField, gbc);

      JFormattedTextField endDateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      endDateField.setValue(selectedDate.plusDays(7));
      gbc.gridx = 0;
      gbc.gridy = 1;
      panel.add(new JLabel("End Date:"), gbc);
      gbc.gridx = 1;
      panel.add(endDateField, gbc);

      Set<String> allCalendars = controller.getService().getCalendarManager().getAllCalendarNames();
      List<String> targetCalendars = allCalendars.stream()

              .collect(Collectors.toList());
      if (targetCalendars.isEmpty()) {
        JOptionPane.showMessageDialog(parentFrame, "No other calendars available to"
                        + " copy to.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      JComboBox<String> targetCalendarDropdown = new JComboBox<>(
              targetCalendars.toArray(new String[0]));
      gbc.gridx = 0;
      gbc.gridy = 2;
      panel.add(new JLabel("Target Calendar:"), gbc);
      gbc.gridx = 1;
      panel.add(targetCalendarDropdown, gbc);

      JFormattedTextField targetStartDateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      targetStartDateField.setValue(selectedDate);
      gbc.gridx = 0;
      gbc.gridy = 3;
      panel.add(new JLabel("Target Start Date:"), gbc);
      gbc.gridx = 1;
      panel.add(targetStartDateField, gbc);

      int result = JOptionPane.showConfirmDialog(parentFrame, panel, "Copy Events"
                      + " Between Dates",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        LocalDate startDate = LocalDate.parse(startDateField.getValue().toString(),
                SwingView.DATE_FORMATTER);
        LocalDate endDate = LocalDate.parse(endDateField.getValue().toString(),
                SwingView.DATE_FORMATTER);
        String targetCalendar = (String) targetCalendarDropdown.getSelectedItem();
        LocalDate targetStartDate = LocalDate.parse(targetStartDateField.getValue().toString(),
                SwingView.DATE_FORMATTER);

        if (endDate.isBefore(startDate)) {
          JOptionPane.showMessageDialog(parentFrame, "End date cannot be before start "
                          + "date.",
                  "Error", JOptionPane.ERROR_MESSAGE);
          return;
        }

        String command = String.format("copy events between %s and %s --target %s to %s",
                startDate.format(SwingView.DATE_FORMATTER),
                endDate.format(SwingView.DATE_FORMATTER),
                targetCalendar,
                targetStartDate.format(SwingView.DATE_FORMATTER));

        boolean success = controller.processCommand(command);
        if (success) {
          JOptionPane.showMessageDialog(parentFrame, "Events copied successfully.",
                  "Success", JOptionPane.INFORMATION_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(parentFrame, "Error copying events: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }
}