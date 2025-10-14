package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

/**
 * Builder class for creating the top panel with navigation and calendar controls.
 */
public class TopPanelBuilder {
  private final SwingView view;
  private final JLabel monthYearLabel;
  private final JComboBox<String> calendarDropdown;
  private final JButton createCalendarButton;
  private final JRadioButton monthViewButton;
  private final JRadioButton weekViewButton;

  /**
   * Constructs a TopPanelBuilder instance.
   *
   * @param view                The SwingView instance
   * @param monthYearLabel      The label for month/year
   * @param calendarDropdown    The calendar selection dropdown
   * @param createCalendarButton The button to create a new calendar
   * @param monthViewButton     The month view toggle button
   * @param weekViewButton      The week view toggle button
   */
  public TopPanelBuilder(SwingView view, JLabel monthYearLabel,
                         JComboBox<String> calendarDropdown,
                         JButton createCalendarButton, JRadioButton monthViewButton,
                         JRadioButton weekViewButton) {
    this.view = view;
    this.monthYearLabel = monthYearLabel;
    this.calendarDropdown = calendarDropdown;
    this.createCalendarButton = createCalendarButton;
    this.monthViewButton = monthViewButton;
    this.weekViewButton = weekViewButton;
  }

  /**
   * Builds the top panel with navigation and controls.
   *
   * @return The constructed JPanel
   */
  public JPanel build() {
    JPanel topPanel = new JPanel(new BorderLayout());

    JPanel monthNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton prevYearButton = new JButton("prev year");
    JButton prevMonthButton = new JButton("<");
    JButton nextMonthButton = new JButton(">");
    JButton nextYearButton = new JButton("next year");
    monthYearLabel.setFont(new Font("Dialog", Font.BOLD, 16));
    monthYearLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

    ButtonGroup viewModeGroup = new ButtonGroup();
    viewModeGroup.add(monthViewButton);
    viewModeGroup.add(weekViewButton);

    prevYearButton.addActionListener(e -> view.changeYear(-1));
    prevMonthButton.addActionListener(e -> view.changeMonth(-1));
    nextMonthButton.addActionListener(e -> view.changeMonth(1));
    nextYearButton.addActionListener(e -> view.changeYear(1));

    monthViewButton.addActionListener(e -> {
      view.setMonthView(true);
      view.updateCalendarDisplay();
    });
    weekViewButton.addActionListener(e -> {
      view.setMonthView(false);
      view.updateCalendarDisplay();
    });

    monthNavPanel.add(prevYearButton);
    monthNavPanel.add(prevMonthButton);
    monthNavPanel.add(monthYearLabel);
    monthNavPanel.add(nextMonthButton);
    monthNavPanel.add(nextYearButton);
    monthNavPanel.add(monthViewButton);
    monthNavPanel.add(weekViewButton);

    JPanel calendarSelectionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    calendarDropdown.setPreferredSize(new Dimension(150, calendarDropdown
            .getPreferredSize().height));
    JButton importButton = new JButton("Import");
    JButton exportButton = new JButton("Export");

    calendarDropdown.addActionListener(e -> view.changeCalendar());
    createCalendarButton.addActionListener(e -> view.showCreateCalendarDialog());
    importButton.addActionListener(e -> view.importCalendar());
    exportButton.addActionListener(e -> view.exportCalendar());

    calendarSelectionPanel.add(new JLabel("Calendar: "));
    calendarSelectionPanel.add(calendarDropdown);
    calendarSelectionPanel.add(createCalendarButton);
    calendarSelectionPanel.add(importButton);
    calendarSelectionPanel.add(exportButton);

    topPanel.add(monthNavPanel, BorderLayout.WEST);
    topPanel.add(calendarSelectionPanel, BorderLayout.EAST);

    return topPanel;
  }
}