package view;

import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Builder class for creating the right panel with action buttons.
 */
public class RightPanelBuilder {
  private final SwingView view;
  private final JLabel selectedDateLabel;

  /**
   * Constructs a RightPanelBuilder instance.
   *
   * @param view             The SwingView instance
   * @param selectedDateLabel The label displaying the selected date
   */
  public RightPanelBuilder(SwingView view, JLabel selectedDateLabel) {
    this.view = view;
    this.selectedDateLabel = selectedDateLabel;
  }

  /**
   * Builds the right panel with action buttons.
   *
   * @return The constructed JPanel
   */
  public JPanel build() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

    selectedDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    selectedDateLabel.setFont(new Font("Dialog", Font.BOLD, 14));
    panel.add(selectedDateLabel);
    panel.add(Box.createVerticalStrut(10));

    JButton viewEventsButton = new JButton("View Events");
    JButton createEventButton = new JButton("Create Event");
    JButton editEventsButton = new JButton("Edit Events");
    JButton editCalendarButton = new JButton("Edit Calendar");
    JButton copyEventButton = new JButton("Copy Event");
    JButton copyEventsOnDateButton = new JButton("Copy Events on Date");
    JButton copyEventsBetweenDatesButton = new JButton("Copy Events Between");
    JButton showStatusButton = new JButton("Show Status");

    viewEventsButton.setPreferredSize(SwingView.BUTTON_SIZE);
    createEventButton.setPreferredSize(SwingView.BUTTON_SIZE);
    editEventsButton.setPreferredSize(SwingView.BUTTON_SIZE);
    editCalendarButton.setPreferredSize(SwingView.BUTTON_SIZE);
    copyEventButton.setPreferredSize(SwingView.BUTTON_SIZE);
    copyEventsOnDateButton.setPreferredSize(SwingView.BUTTON_SIZE);
    copyEventsBetweenDatesButton.setPreferredSize(SwingView.BUTTON_SIZE);
    showStatusButton.setPreferredSize(SwingView.BUTTON_SIZE);

    viewEventsButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    createEventButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    editEventsButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    editCalendarButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    copyEventButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    copyEventsOnDateButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    copyEventsBetweenDatesButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    showStatusButton.setAlignmentX(Component.LEFT_ALIGNMENT);

    viewEventsButton.addActionListener(e -> view.viewEvents());
    createEventButton.addActionListener(e -> view.showCreateEventDialog());
    editEventsButton.addActionListener(e -> view.showEditEventsDialog());
    editCalendarButton.addActionListener(e -> view.showEditCalendarDialog());
    copyEventButton.addActionListener(e -> view.showCopyEventDialog());
    copyEventsOnDateButton.addActionListener(e -> view.showCopyEventsOnDateDialog());
    copyEventsBetweenDatesButton.addActionListener(e -> view
            .showCopyEventsBetweenDatesDialog());
    showStatusButton.addActionListener(e -> view.showStatus());

    panel.add(viewEventsButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(createEventButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(editEventsButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(editCalendarButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(copyEventButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(copyEventsOnDateButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(copyEventsBetweenDatesButton);
    panel.add(Box.createVerticalStrut(10));
    panel.add(showStatusButton);
    panel.add(Box.createVerticalGlue());

    return panel;
  }
}