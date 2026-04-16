package cz.knihovna;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class KalendarPanel extends JPanel {
    private static final String[] DNY_V_TYDNU = {"Po", "Ut", "St", "Ct", "Pa", "So", "Ne"};
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final JLabel monthLabel;
    private final JPanel daysPanel;
    private final List<JButton> dayButtons = new ArrayList<>();

    private LocalDate selectedDate;
    private YearMonth displayedMonth;

    public KalendarPanel() {
        selectedDate = LocalDate.now();
        displayedMonth = YearMonth.from(selectedDate);

        setLayout(new BorderLayout(6, 6));

        JButton previousButton = new JButton("<");
        previousButton.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            refreshCalendar();
        });

        JButton nextButton = new JButton(">");
        nextButton.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            refreshCalendar();
        });

        monthLabel = new JLabel("", JLabel.CENTER);
        monthLabel.setFont(monthLabel.getFont().deriveFont(Font.BOLD));

        JPanel headerPanel = new JPanel(new BorderLayout(6, 0));
        headerPanel.add(previousButton, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(nextButton, BorderLayout.EAST);

        JPanel weekDaysPanel = new JPanel(new GridLayout(1, 7, 4, 4));
        for (String day : DNY_V_TYDNU) {
            JLabel label = new JLabel(day, JLabel.CENTER);
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            weekDaysPanel.add(label);
        }

        daysPanel = new JPanel(new GridLayout(6, 7, 4, 4));
        for (int i = 0; i < 42; i++) {
            JButton dayButton = new JButton();
            dayButton.setFocusPainted(false);
            dayButton.addActionListener(e -> {
                Object value = dayButton.getClientProperty("date");
                if (value instanceof LocalDate date) {
                    selectedDate = date;
                    displayedMonth = YearMonth.from(date);
                    refreshCalendar();
                }
            });
            dayButtons.add(dayButton);
            daysPanel.add(dayButton);
        }

        JPanel centerPanel = new JPanel(new BorderLayout(0, 6));
        centerPanel.add(weekDaysPanel, BorderLayout.NORTH);
        centerPanel.add(daysPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        refreshCalendar();
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(LocalDate selectedDate) {
        this.selectedDate = selectedDate;
        displayedMonth = YearMonth.from(selectedDate);
        refreshCalendar();
    }

    private void refreshCalendar() {
        monthLabel.setText(displayedMonth.format(FORMATTER));

        LocalDate firstDayOfMonth = displayedMonth.atDay(1);
        int firstColumn = convertDayOfWeek(firstDayOfMonth.getDayOfWeek());
        int daysInMonth = displayedMonth.lengthOfMonth();

        for (int i = 0; i < dayButtons.size(); i++) {
            JButton dayButton = dayButtons.get(i);
            int dayNumber = i - firstColumn + 1;

            if (dayNumber < 1 || dayNumber > daysInMonth) {
                dayButton.setText("");
                dayButton.putClientProperty("date", null);
                dayButton.setEnabled(false);
                dayButton.setBackground(null);
                dayButton.setOpaque(false);
                continue;
            }

            LocalDate date = displayedMonth.atDay(dayNumber);
            dayButton.setText(String.valueOf(dayNumber));
            dayButton.putClientProperty("date", date);
            dayButton.setEnabled(true);
            dayButton.setOpaque(true);

            if (date.equals(selectedDate)) {
                dayButton.setBackground(new Color(173, 216, 230));
            } else {
                dayButton.setBackground(null);
            }
        }
    }

    private int convertDayOfWeek(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> 0;
            case TUESDAY -> 1;
            case WEDNESDAY -> 2;
            case THURSDAY -> 3;
            case FRIDAY -> 4;
            case SATURDAY -> 5;
            case SUNDAY -> 6;
        };
    }
}
