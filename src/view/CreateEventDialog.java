package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.JFrame;


import controller.GUIControllerListener;

/**
 * Dialog for creating a new event in the calendar.
 */
public class CreateEventDialog {
  private final GUIControllerListener controller;
  private final LocalDate selectedDate;
  private final String activeCalendar;
  private JFrame parentFrame;

  /**
   * Constructs a CreateEventDialog instance.
   *
   * @param parentFrame    The parent JFrame
   * @param controller     The GUI controller listener
   * @param selectedDate   The selected date
   * @param activeCalendar The active calendar name
   */
  public CreateEventDialog(JFrame parentFrame, GUIControllerListener controller,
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
   * Displays the create event dialog.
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

      JTextField subjectField = new JTextField(20);
      gbc.gridx = 0;
      gbc.gridy = 0;
      panel.add(new JLabel("Subject:"), gbc);
      gbc.gridx = 1;
      panel.add(subjectField, gbc);

      JRadioButton allDayButton = new JRadioButton("All Day Event");
      JRadioButton timeButton = new JRadioButton("Time-Specific Event");
      ButtonGroup typeGroup = new ButtonGroup();
      typeGroup.add(allDayButton);
      typeGroup.add(timeButton);
      allDayButton.setSelected(true);

      JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      typePanel.add(allDayButton);
      typePanel.add(timeButton);

      gbc.gridx = 0;
      gbc.gridy = 1;
      panel.add(new JLabel("Event Type:"), gbc);
      gbc.gridx = 1;
      panel.add(typePanel, gbc);

      JFormattedTextField dateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      dateField.setValue(selectedDate);
      gbc.gridx = 0;
      gbc.gridy = 2;
      panel.add(new JLabel("Date:"), gbc);
      gbc.gridx = 1;
      panel.add(dateField, gbc);

      JSpinner startTimeSpinner = new JSpinner(new SpinnerDateModel());
      JSpinner.DateEditor startTimeEditor = new JSpinner.DateEditor(startTimeSpinner,
              "HH:mm");
      startTimeSpinner.setEditor(startTimeEditor);
      startTimeSpinner.setEnabled(false);

      JSpinner endTimeSpinner = new JSpinner(new SpinnerDateModel());
      JSpinner.DateEditor endTimeEditor = new JSpinner.DateEditor(endTimeSpinner,
              "HH:mm");
      endTimeSpinner.setEditor(endTimeEditor);
      endTimeSpinner.setValue(new Date(((Date) startTimeSpinner.getValue()).getTime() + 3600000));
      endTimeSpinner.setEnabled(false);

      JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      timePanel.add(new JLabel("Start:"));
      timePanel.add(startTimeSpinner);
      timePanel.add(new JLabel("End:"));
      timePanel.add(endTimeSpinner);

      gbc.gridx = 0;
      gbc.gridy = 3;
      panel.add(new JLabel("Times:"), gbc);
      gbc.gridx = 1;
      panel.add(timePanel, gbc);

      timeButton.addActionListener(e -> {
        startTimeSpinner.setEnabled(true);
        endTimeSpinner.setEnabled(true);
      });

      allDayButton.addActionListener(e -> {
        startTimeSpinner.setEnabled(false);
        endTimeSpinner.setEnabled(false);
      });

      JCheckBox recurringCheckBox = new JCheckBox("Recurring Event");
      gbc.gridx = 0;
      gbc.gridy = 4;
      panel.add(new JLabel("Recurrence:"), gbc);
      gbc.gridx = 1;
      panel.add(recurringCheckBox, gbc);

      JPanel weekdaysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      JCheckBox monCheck = new JCheckBox("M");
      JCheckBox tueCheck = new JCheckBox("T");
      JCheckBox wedCheck = new JCheckBox("W");
      JCheckBox thuCheck = new JCheckBox("R");
      JCheckBox friCheck = new JCheckBox("F");
      JCheckBox satCheck = new JCheckBox("S");
      JCheckBox sunCheck = new JCheckBox("U");

      weekdaysPanel.add(monCheck);
      weekdaysPanel.add(tueCheck);
      weekdaysPanel.add(wedCheck);
      weekdaysPanel.add(thuCheck);
      weekdaysPanel.add(friCheck);
      weekdaysPanel.add(satCheck);
      weekdaysPanel.add(sunCheck);
      weekdaysPanel.setEnabled(false);

      for (Component c : weekdaysPanel.getComponents()) {
        c.setEnabled(false);
      }

      gbc.gridx = 0;
      gbc.gridy = 5;
      panel.add(new JLabel("Weekdays:"), gbc);
      gbc.gridx = 1;
      panel.add(weekdaysPanel, gbc);

      JRadioButton occurrencesButton = new JRadioButton("Number of Occurrences");
      JRadioButton untilDateButton = new JRadioButton("Until Date");
      ButtonGroup recurrenceEndGroup = new ButtonGroup();
      recurrenceEndGroup.add(occurrencesButton);
      recurrenceEndGroup.add(untilDateButton);
      occurrencesButton.setSelected(true);
      occurrencesButton.setEnabled(false);
      untilDateButton.setEnabled(false);

      JPanel recurrenceEndPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      recurrenceEndPanel.add(occurrencesButton);
      recurrenceEndPanel.add(untilDateButton);

      gbc.gridx = 0;
      gbc.gridy = 6;
      panel.add(new JLabel("Recurrence End:"), gbc);
      gbc.gridx = 1;
      panel.add(recurrenceEndPanel, gbc);

      JSpinner occurrencesSpinner = new JSpinner(new SpinnerNumberModel(10, 1,
              100, 1));
      occurrencesSpinner.setEnabled(false);

      JFormattedTextField untilDateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      untilDateField.setValue(selectedDate.plusMonths(1));
      untilDateField.setEnabled(false);

      JPanel recurrenceEndDetails = new JPanel(new FlowLayout(FlowLayout.LEFT));
      recurrenceEndDetails.add(new JLabel("Occurrences:"));
      recurrenceEndDetails.add(occurrencesSpinner);
      recurrenceEndDetails.add(new JLabel("Until:"));
      recurrenceEndDetails.add(untilDateField);

      gbc.gridx = 0;
      gbc.gridy = 7;
      gbc.gridwidth = 2;
      panel.add(recurrenceEndDetails, gbc);
      gbc.gridwidth = 1;

      recurringCheckBox.addActionListener(e -> {
        boolean isRecurring = recurringCheckBox.isSelected();
        for (Component c : weekdaysPanel.getComponents()) {
          c.setEnabled(isRecurring);
        }
        occurrencesButton.setEnabled(isRecurring);
        untilDateButton.setEnabled(isRecurring);
        occurrencesSpinner.setEnabled(isRecurring && occurrencesButton.isSelected());
        untilDateField.setEnabled(isRecurring && untilDateButton.isSelected());
      });

      occurrencesButton.addActionListener(e -> {
        occurrencesSpinner.setEnabled(true);
        untilDateField.setEnabled(false);
      });

      untilDateButton.addActionListener(e -> {
        occurrencesSpinner.setEnabled(false);
        untilDateField.setEnabled(true);
      });

      JTextField locationField = new JTextField(20);
      JTextArea descriptionArea = new JTextArea(3, 20);
      descriptionArea.setLineWrap(true);
      descriptionArea.setWrapStyleWord(true);
      JScrollPane descScrollPane = new JScrollPane(descriptionArea);

      gbc.gridx = 0;
      gbc.gridy = 8;
      panel.add(new JLabel("Location:"), gbc);
      gbc.gridx = 1;
      panel.add(locationField, gbc);

      gbc.gridx = 0;
      gbc.gridy = 9;
      panel.add(new JLabel("Description:"), gbc);
      gbc.gridx = 1;
      panel.add(descScrollPane, gbc);

      JScrollPane scrollPane = new JScrollPane(panel);
      scrollPane.setPreferredSize(new Dimension(450, 400));

      int result = JOptionPane.showConfirmDialog(parentFrame, scrollPane, "Create New Event",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        String subject = subjectField.getText().trim();
        if (subject.isEmpty()) {
          JOptionPane.showMessageDialog(parentFrame, "Event subject cannot be empty.",
                  "Error", JOptionPane.ERROR_MESSAGE);
          return;
        }

        StringBuilder command = new StringBuilder("create event \"" + subject + "\"");

        LocalDate eventDate = LocalDate.parse(dateField.getValue().toString(),
                SwingView.DATE_FORMATTER);

        if (allDayButton.isSelected()) {
          command.append(" on ").append(eventDate.format(SwingView.DATE_FORMATTER));
        } else {
          Date startTime = (Date) startTimeSpinner.getValue();
          Date endTime = (Date) endTimeSpinner.getValue();

          Calendar cal = Calendar.getInstance();
          cal.setTime(startTime);
          int startHour = cal.get(Calendar.HOUR_OF_DAY);
          int startMinute = cal.get(Calendar.MINUTE);

          cal.setTime(endTime);
          int endHour = cal.get(Calendar.HOUR_OF_DAY);
          int endMinute = cal.get(Calendar.MINUTE);

          LocalDateTime startDateTime = eventDate.atTime(startHour, startMinute);
          LocalDateTime endDateTime = eventDate.atTime(endHour, endMinute);

          if (endDateTime.isBefore(startDateTime) || endDateTime.equals(startDateTime)) {
            JOptionPane.showMessageDialog(parentFrame, "End time must be after start "
                            + "time.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
          }

          DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
          command.append(" from ").append(startDateTime.format(dtf))
                  .append(" to ").append(endDateTime.format(dtf));
        }

        if (recurringCheckBox.isSelected()) {
          StringBuilder weekdays = new StringBuilder();
          if (monCheck.isSelected()) {
            weekdays.append("M");
          }
          if (tueCheck.isSelected()) {
            weekdays.append("T");
          }
          if (wedCheck.isSelected()) {
            weekdays.append("W");
          }
          if (thuCheck.isSelected()) {
            weekdays.append("R");
          }
          if (friCheck.isSelected()) {
            weekdays.append("F");
          }
          if (satCheck.isSelected()) {
            weekdays.append("S");
          }
          if (sunCheck.isSelected()) {
            weekdays.append("U");
          }

          if (weekdays.length() == 0) {
            JOptionPane.showMessageDialog(parentFrame, "You must select at least "
                            + "one weekday for a recurring event.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
          }

          command.append(" repeats ").append(weekdays);

          if (occurrencesButton.isSelected()) {
            int occurrences = (Integer) occurrencesSpinner.getValue();
            command.append(" for ").append(occurrences).append(" times");
          } else {
            LocalDate untilDate = LocalDate.parse(untilDateField.getValue().toString(),
                    SwingView.DATE_FORMATTER);
            if (untilDate.isBefore(eventDate)) {
              JOptionPane.showMessageDialog(parentFrame, "Until date must be after"
                              + " start date.",
                      "Error", JOptionPane.ERROR_MESSAGE);
              return;
            }
            command.append(" until ").append(untilDate.format(SwingView.DATE_FORMATTER));
          }
        }

        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (!location.isEmpty()) {
          command.append(" with location \"").append(location).append("\"");
        }

        if (!description.isEmpty()) {
          command.append(" with description \"").append(description).append("\"");
        }

        boolean success = controller.processCommand(command.toString());

      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(parentFrame, "Error creating event: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }
}