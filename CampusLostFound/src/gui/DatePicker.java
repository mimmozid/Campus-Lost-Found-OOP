package gui;

import java.awt.*;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

import model.Date;

/** A text field with a pop-up calendar. */
public class DatePicker extends JPanel {
    private final JTextField field = new JTextField(10);
    private final JButton button = new JButton("Pick");
    private final JPopupMenu popup = new JPopupMenu();
    private Date date;
    private YearMonth shown;

    public DatePicker() {
        super(new BorderLayout(4, 0));
        field.setEditable(false);   // the user must use the calendar
        add(field, BorderLayout.CENTER);
        add(button, BorderLayout.EAST);
        button.addActionListener(e -> {
            shown = YearMonth.of(date.getYear(), date.getMonth());
            drawCalendar();
            popup.show(this, 0, getHeight());
        });
        setDate(Date.today());
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
        field.setText(date.toString());
    }

    private void drawCalendar() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        header.add(navButton("<<", -12));
        header.add(navButton("<", -1));
        header.add(new JLabel(shown.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))));
        header.add(navButton(">", 1));
        header.add(navButton(">>", 12));

        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        for (String day : new String[] {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"}) {
            grid.add(new JLabel(day, SwingConstants.CENTER));
        }
        int blanks = shown.atDay(1).getDayOfWeek().getValue() % 7;   // Sunday = 0
        for (int i = 0; i < blanks; i++) {
            grid.add(new JLabel());
        }
        for (int d = 1; d <= shown.lengthOfMonth(); d++) {
            Date value = new Date(d, shown.getMonthValue(), shown.getYear());
            JButton dayButton = new JButton(String.valueOf(d));
            if (value.equals(date)) {
                dayButton.setFont(dayButton.getFont().deriveFont(Font.BOLD));
            }
            dayButton.addActionListener(e -> {
                setDate(value);
                popup.setVisible(false);
            });
            grid.add(dayButton);
        }

        popup.removeAll();
        popup.setLayout(new BorderLayout());
        popup.add(header, BorderLayout.NORTH);
        popup.add(grid, BorderLayout.CENTER);
        popup.revalidate();
        popup.pack();
        popup.repaint();
    }

    private JButton navButton(String text, int months) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            shown = shown.plusMonths(months);
            drawCalendar();
        });
        return b;
    }
}
