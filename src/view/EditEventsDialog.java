package view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.FlowLayout;
import java.awt.Insets;

import javax.swing.ButtonGroup;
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
import javax.swing.JFrame;
import controller.GUIControllerListener;
import model.IEvent;

/**
 * Dialog for editing events on a specific date.
 */
public class EditEventsDialog {
  private final GUIControllerListener controller;
  private final LocalDate selectedDate;
  private final String activeCalendar;
  private JFrame parentFrame;

  /**
   * Constructs an EditEventsDialog instance.
   *
   * @param parentFrame    The parent JFrame
   * @param controller     The GUI controller listener
   * @param selectedDate   The selected date
   * @param activeCalendar The active calendar name
   */
  public EditEventsDialog(JFrame parentFrame, GUIControllerListener controller,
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
   * Displays the edit events dialog.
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
                "No events to edit on " + selectedDate.format(SwingView.DATE_FORMATTER),
                "No Events", JOptionPane.INFORMATION_MESSAGE);
        return;
      }

      StringBuilder eventsList = new StringBuilder("Events found on " + selectedDate
              .format(SwingView.DATE_FORMATTER) + ":\n");
      for (IEvent event : events) {
        eventsList.append(" - ").append(event.getSubject())
                .append(" (Start: ").append(event.getStart())
                .append(", End: ").append(event.getEnd())
                .append(")\n");
      }
      System.out.println(eventsList);

      String[] eventNames = events.stream().map(IEvent::getSubject).toArray(String[]::new);
      String selectedEventName = (String) JOptionPane.showInputDialog(
              parentFrame,
              "Select an event to edit:\n" + eventsList,
              "Edit Events",
              JOptionPane.PLAIN_MESSAGE,
              null,
              eventNames,
              eventNames[0]
      );

      if (selectedEventName == null) {
        return;
      }

      IEvent eventToEdit = events.stream()
              .filter(e -> e.getSubject().equals(selectedEventName))
              .findFirst()
              .orElse(null);

      if (eventToEdit == null) {
        JOptionPane.showMessageDialog(parentFrame, "Selected event not found.",
                "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }

      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 5, 5, 5);
      gbc.anchor = GridBagConstraints.WEST;
      gbc.fill = GridBagConstraints.HORIZONTAL;

      JTextField subjectField = new JTextField(eventToEdit.getSubject(), 20);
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
      boolean isAllDay = eventToEdit.isAllDay();
      allDayButton.setSelected(isAllDay);
      timeButton.setSelected(!isAllDay);

      JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      typePanel.add(allDayButton);
      typePanel.add(timeButton);

      gbc.gridx = 0;
      gbc.gridy = 1;
      panel.add(new JLabel("Event Type:"), gbc);
      gbc.gridx = 1;
      panel.add(typePanel, gbc);

      LocalDate eventDate = ((LocalDateTime) eventToEdit.getStart()).toLocalDate();
      JFormattedTextField dateField = new JFormattedTextField(SwingView.DATE_FORMATTER);
      dateField.setValue(eventDate);
      gbc.gridx = 0;
      gbc.gridy = 2;
      panel.add(new JLabel("Date:"), gbc);
      gbc.gridx = 1;
      panel.add(dateField, gbc);

      LocalDateTime startTime = (LocalDateTime) eventToEdit.getStart();
      LocalDateTime endTime = eventToEdit.getEnd();
      JSpinner startTimeSpinner = new JSpinner(new SpinnerDateModel());
      JSpinner.DateEditor startTimeEditor = new JSpinner.DateEditor(startTimeSpinner,
              "HH:mm");
      startTimeSpinner.setEditor(startTimeEditor);
      startTimeSpinner.setEnabled(!isAllDay);
      Calendar cal = Calendar.getInstance();
      cal.set(Calendar.HOUR_OF_DAY, startTime.getHour());
      cal.set(Calendar.MINUTE, startTime.getMinute());
      startTimeSpinner.setValue(cal.getTime());

      JSpinner endTimeSpinner = new JSpinner(new SpinnerDateModel());
      JSpinner.DateEditor endTimeEditor = new JSpinner.DateEditor(endTimeSpinner,
              "HH:mm");
      endTimeSpinner.setEditor(endTimeEditor);
      endTimeSpinner.setEnabled(!isAllDay);
      cal.set(Calendar.HOUR_OF_DAY, endTime.getHour());
      cal.set(Calendar.MINUTE, endTime.getMinute());
      endTimeSpinner.setValue(cal.getTime());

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

      JTextField locationField = new JTextField(eventToEdit.getLocation() != null
              ? eventToEdit.getLocation() : "");
      JTextArea descriptionArea = new JTextArea(eventToEdit.getDescription() != null
              ? eventToEdit.getDescription() : "", 3, 20);
      JScrollPane descScrollPane = new JScrollPane(descriptionArea);

      gbc.gridx = 0;
      gbc.gridy = 4;
      panel.add(new JLabel("Location:"), gbc);
      gbc.gridx = 1;
      panel.add(locationField, gbc);

      gbc.gridx = 0;
      gbc.gridy = 5;
      panel.add(new JLabel("Description:"), gbc);
      gbc.gridx = 1;
      panel.add(descScrollPane, gbc);

      JScrollPane scrollPane = new JScrollPane(panel);
      scrollPane.setPreferredSize(new Dimension(450, 300));

      int result = JOptionPane.showConfirmDialog(parentFrame, scrollPane, "Edit Event",
              JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        String newSubject = subjectField.getText().trim();
        if (newSubject.isEmpty()) {
          JOptionPane.showMessageDialog(parentFrame,
                  "Event subject cannot be empty.",
                  "Error",
                  JOptionPane.ERROR_MESSAGE);
          return;
        }

        boolean hasChanges = false;
        boolean success = true;
        StringBuilder errorMessages = new StringBuilder();

        LocalDate newEventDate = LocalDate.parse(dateField.getValue().toString(),
                SwingView.DATE_FORMATTER);
        boolean newIsAllDay = allDayButton.isSelected();
        LocalDateTime newStartDateTime = null;
        LocalDateTime newEndDateTime = null;

        if (!newIsAllDay) {
          Date newStartTime = (Date) startTimeSpinner.getValue();
          Date newEndTime = (Date) endTimeSpinner.getValue();

          cal.setTime(newStartTime);
          int startHour = cal.get(Calendar.HOUR_OF_DAY);
          int startMinute = cal.get(Calendar.MINUTE);

          cal.setTime(newEndTime);
          int endHour = cal.get(Calendar.HOUR_OF_DAY);
          int endMinute = cal.get(Calendar.MINUTE);

          newStartDateTime = newEventDate.atTime(startHour, startMinute);
          newEndDateTime = newEventDate.atTime(endHour, endMinute);
        } else {
          newStartDateTime = newEventDate.atStartOfDay();
          newEndDateTime = newEventDate.atTime(23, 59);
        }

        boolean dateChanged = !newEventDate.equals(((LocalDateTime) eventToEdit.getStart())
                .toLocalDate());
        boolean allDayStatusChanged = isAllDay != newIsAllDay;
        boolean timeChanged = false;
        if (!newIsAllDay && !isAllDay) {
          timeChanged = newStartDateTime.getHour() != startTime.getHour()
                  || newStartDateTime.getMinute() != startTime.getMinute()
                  || newEndDateTime.getHour() != endTime.getHour()
                  || newEndDateTime.getMinute() != endTime.getMinute();
        }
        boolean dateOrTimeChanged = dateChanged || allDayStatusChanged || timeChanged;

        if (dateOrTimeChanged) {
          String eventNameForCommand = eventToEdit.getSubject().contains(" ") ? "\""
                  + eventToEdit.getSubject() + "\"" : eventToEdit.getSubject();
          if (allDayStatusChanged) {
            String allDayCommand = String.format("edit events allday %s %b",
                    eventNameForCommand,
                    newIsAllDay);
            if (!controller.processCommand(allDayCommand)) {
              success = false;
              errorMessages.append("Failed to update all-day status.\n");
            } else {
              hasChanges = true;
            }
          }

          if (!newIsAllDay) {
            String startCommand = String.format("edit event start %s from %s to %s with %s",
                    eventNameForCommand,
                    startTime.format(SwingView.DATE_TIME_FORMATTER),
                    endTime.format(SwingView.DATE_TIME_FORMATTER),
                    newStartDateTime.format(SwingView.DATE_TIME_FORMATTER));
            if (!controller.processCommand(startCommand)) {
              success = false;
              errorMessages.append("Failed to update start time.\n");
            } else {
              hasChanges = true;
              String endCommand = String.format("edit event end %s from %s to %s with %s",
                      eventNameForCommand,
                      startTime.format(SwingView.DATE_TIME_FORMATTER),
                      endTime.format(SwingView.DATE_TIME_FORMATTER),
                      newEndDateTime.format(SwingView.DATE_TIME_FORMATTER));
              if (!controller.processCommand(endCommand)) {
                success = false;
                errorMessages.append("Failed to update end time.\n");
              }
            }
          } else {
            String startCommand = String.format("edit events start %s %s",
                    eventNameForCommand,
                    newStartDateTime.format(SwingView.DATE_TIME_FORMATTER));
            if (!controller.processCommand(startCommand)) {
              success = false;
              errorMessages.append("Failed to update start time.\n");
            } else {
              hasChanges = true;
            }
          }
        }

        if (!newSubject.equals(eventToEdit.getSubject())) {
          String eventNameForCommand = eventToEdit.getSubject().contains(" ") ? "\""
                  + eventToEdit.getSubject() + "\"" : eventToEdit.getSubject();
          String newSubjectForCommand = newSubject.contains(" ") ? "\"" + newSubject
                  + "\"" : newSubject;
          String command = String.format("edit events subject %s %s",
                  eventNameForCommand,
                  newSubjectForCommand);
          if (!controller.processCommand(command)) {
            success = false;
            errorMessages.append("Failed to update subject.\n");
          } else {
            hasChanges = true;
          }
        }

        String newLocation = locationField.getText().trim();
        String currentLocation = eventToEdit.getLocation() != null
                ? eventToEdit.getLocation() : "";
        if (!newLocation.equals(currentLocation)) {
          String eventNameForCommand = eventToEdit.getSubject().contains(" ") ? "\""
                  + eventToEdit.getSubject() + "\"" : eventToEdit.getSubject();
          String newLocationForCommand = newLocation.contains(" ") ? "\"" + newLocation
                  + "\"" : newLocation;
          String command = String.format("edit events location %s %s",
                  eventNameForCommand,
                  newLocationForCommand);
          if (!controller.processCommand(command)) {
            success = false;
            errorMessages.append("Failed to update location.\n");
          } else {
            hasChanges = true;
          }
        }

        String newDescription = descriptionArea.getText().trim();
        String currentDescription = eventToEdit.getDescription() != null
                ? eventToEdit.getDescription() : "";
        if (!newDescription.equals(currentDescription)) {
          String eventNameForCommand = eventToEdit.getSubject().contains(" ") ? "\""
                  + eventToEdit.getSubject() + "\"" : eventToEdit.getSubject();
          String newDescriptionForCommand = newDescription.contains(" ") ? "\""
                  + newDescription + "\"" : newDescription;
          String command = String.format("edit events description %s %s",
                  eventNameForCommand,
                  newDescriptionForCommand);
          if (!controller.processCommand(command)) {
            success = false;
            errorMessages.append("Failed to update description.\n");
          } else {
            hasChanges = true;
          }
        }

        if (!hasChanges) {
          JOptionPane.showMessageDialog(parentFrame,
                  "No changes made to the event.",
                  "Information",
                  JOptionPane.INFORMATION_MESSAGE);
          return;
        }

        if (success) {
          JOptionPane.showMessageDialog(parentFrame,
                  "Event updated successfully.",
                  "Success",
                  JOptionPane.INFORMATION_MESSAGE);
        } else {
          JOptionPane.showMessageDialog(parentFrame,
                  "Some changes could not be applied:\n" + errorMessages,
                  "Edit Error",
                  JOptionPane.ERROR_MESSAGE);
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(parentFrame,
              "Error editing events: " + e.getMessage(),
              "Error",
              JOptionPane.ERROR_MESSAGE);
    }
  }
}