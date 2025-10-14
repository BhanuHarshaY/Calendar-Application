package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import model.IEvent;

/**
 * Builder class for creating day panels in month or week views.
 */
public class DayPanelBuilder {
  private final SwingView view;
  private final LocalDate date;
  private final Map<String, Color> calendarColors;
  private final String activeCalendar;
  private final List<IEvent> events;

  /**
   * Constructs a DayPanelBuilder instance.
   *
   * @param view           The SwingView instance
   * @param date           The date for the panel
   * @param calendarColors The map of calendar colors
   * @param activeCalendar The active calendar name
   * @param events         The list of events for the date
   */
  public DayPanelBuilder(SwingView view, LocalDate date, Map<String, Color> calendarColors,
                         String activeCalendar, List<IEvent> events) {
    this.view = view;
    this.date = date;
    this.calendarColors = calendarColors;
    this.activeCalendar = activeCalendar;
    this.events = events;
  }

  /**
   * Builds a day panel for the month view.
   *
   * @return The constructed JPanel
   */
  public JPanel buildMonthView() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

    JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()), SwingConstants.CENTER);
    panel.add(dayLabel, BorderLayout.NORTH);

    if (date.equals(LocalDate.now())) {
      panel.setBackground(SwingView.TODAY_HIGHLIGHT_COLOR);
      dayLabel.setFont(new Font("Dialog", Font.BOLD, 12));
    }

    if (date.equals(view.getSelectedDate())) {
      panel.setBorder(BorderFactory.createLineBorder(SwingView.SELECTED_HIGHLIGHT_COLOR,
              2));
    }

    if (activeCalendar != null && !events.isEmpty()) {
      JPanel eventsIndicator = new JPanel();
      eventsIndicator.setPreferredSize(new Dimension(panel.getWidth(), 5));
      Color calendarColor = calendarColors.getOrDefault(activeCalendar,
              SwingView.DEFAULT_CALENDAR_COLOR);
      eventsIndicator.setBackground(calendarColor);
      panel.add(eventsIndicator, BorderLayout.SOUTH);
    }

    panel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        view.setSelectedDate(date);
        view.updateCalendarDisplay();
      }
    });

    return panel;
  }

  /**
   * Builds a day panel for the week view.
   *
   * @return The constructed JPanel
   */
  public JPanel buildWeekView() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

    JLabel dayLabel = new JLabel(date.getDayOfMonth() + " (" + date.getDayOfWeek()
            .getDisplayName(TextStyle.SHORT, Locale.getDefault()) + ")", SwingConstants.CENTER);
    panel.add(dayLabel, BorderLayout.NORTH);

    if (date.equals(LocalDate.now())) {
      panel.setBackground(SwingView.TODAY_HIGHLIGHT_COLOR);
      dayLabel.setFont(new Font("Dialog", Font.BOLD, 12));
    }

    if (date.equals(view.getSelectedDate())) {
      panel.setBorder(BorderFactory.createLineBorder(SwingView.SELECTED_HIGHLIGHT_COLOR,
              2));
    }

    JPanel eventsPanel = new JPanel();
    eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
    if (activeCalendar != null) {
      for (IEvent event : events) {
        JLabel eventLabel = new JLabel(event.getSubject() + " ("
                + (event.isAllDay() ? "All Day" :
                ((LocalDateTime) event.getStart()).format(SwingView.TIME_FORMATTER) + " - "
                        + ((LocalDateTime) event.getEndDateTime())
                                .format(SwingView.TIME_FORMATTER)) + ")");
        eventLabel.setForeground(calendarColors.getOrDefault(activeCalendar,
                SwingView.DEFAULT_CALENDAR_COLOR));
        eventsPanel.add(eventLabel);
      }
    }

    JScrollPane eventsScrollPane = new JScrollPane(eventsPanel);
    panel.add(eventsScrollPane, BorderLayout.CENTER);

    panel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        view.setSelectedDate(date);
        view.updateCalendarDisplay();
      }
    });

    return panel;
  }
}