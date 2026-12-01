package service;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Provides consistent date/time formatting and lightweight Swing date/time
 * picker components without external libraries or built-in collections.
 */
public final class DateTimePickerUtil {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private static final DateTimeFormatter FLEXIBLE_12H_TIME = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("h:mm a")
            .toFormatter(Locale.ENGLISH);

    private static final DateTimeFormatter FLEXIBLE_24H_TIME =
            DateTimeFormatter.ofPattern("H:mm");

    private static final Color THEME_MAROON = new Color(110, 36, 64);
    private static final Color THEME_PINK_HEADER = new Color(250, 214, 229);
    private static final Color THEME_PINK_BTN = new Color(250, 211, 227);
    private static final Color THEME_PINK_BORDER = new Color(231, 168, 194);
    private static final Color THEME_SELECTED = new Color(200, 83, 123);
    private static final Color THEME_TODAY_BG = new Color(253, 236, 243);
    private static final Color TEXT_DARK = new Color(30, 30, 30);

    private DateTimePickerUtil() {
    }

    /**
     * Returns current system date in yyyy-MM-dd format.
     */
    public static String getCurrentDateString() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    /**
     * Returns current system time in hh:mm a format (e.g. 10:30 AM).
     */
    public static String getCurrentTimeString() {
        return LocalTime.now().format(TIME_FORMATTER);
    }

    /**
     * Parses a date string in yyyy-MM-dd format, returning null if blank or invalid.
     */
    public static LocalDate parseDateOrNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /**
     * Parses a time string (12-hour "hh:mm a" / "h:mm a" or 24-hour "H:mm"),
     * returning null if blank or invalid.
     */
    public static LocalTime parseTimeOrNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String clean = text.trim().replaceAll("\\s+", " ");
        try {
            return LocalTime.parse(clean, TIME_FORMATTER);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalTime.parse(clean, FLEXIBLE_12H_TIME);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalTime.parse(clean, FLEXIBLE_24H_TIME);
        } catch (DateTimeParseException ignored) {
        }
        return null;
    }

    /**
     * Formats any valid time string consistently to "hh:mm a".
     */
    public static String formatTimeConsistently(LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : getCurrentTimeString();
    }

    /**
     * Configures a clickable calendar icon label to open the Swing date picker
     * for the target text field without overwriting existing field text unless picked.
     */
    public static void attachDatePicker(JLabel triggerIcon, JTextField targetField) {
        triggerIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        triggerIcon.setToolTipText("Click to select a date");
        triggerIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showDatePicker(triggerIcon, targetField);
            }
        });
    }

    /**
     * Opens a modal Swing calendar popup aligned near the anchor component.
     */
    public static void showDatePicker(Component anchor, JTextField targetField) {
        LocalDate parsed = parseDateOrNull(targetField.getText());
        LocalDate initialDate = parsed != null ? parsed : LocalDate.now();
        Window owner = SwingUtilities.getWindowAncestor(anchor);

        JDialog dialog = new JDialog(owner);
        dialog.setUndecorated(true);
        dialog.setModal(true);

        JPanel container = new JPanel(new BorderLayout(0, 6));
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME_MAROON, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        final YearMonth[] shownMonth = {YearMonth.from(initialDate)};
        final LocalDate selectedDate = parsed;

        JPanel navPanel = new JPanel(new BorderLayout(6, 0));
        navPanel.setBackground(THEME_MAROON);
        navPanel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JButton btnPrev = createFlatHeaderButton("<");
        JButton btnNext = createFlatHeaderButton(">");
        JLabel lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMonthYear.setForeground(Color.WHITE);

        navPanel.add(btnPrev, BorderLayout.WEST);
        navPanel.add(lblMonthYear, BorderLayout.CENTER);
        navPanel.add(btnNext, BorderLayout.EAST);

        JPanel daysGrid = new JPanel(new GridLayout(7, 7, 3, 3));
        daysGrid.setBackground(Color.WHITE);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        footerPanel.setBackground(Color.WHITE);
        JButton btnToday = createFooterButton("Today");
        JButton btnClear = createFooterButton("Clear");
        JButton btnClose = createFooterButton("Close");
        footerPanel.add(btnToday);
        footerPanel.add(btnClear);
        footerPanel.add(btnClose);

        Runnable rebuildGrid = () -> {
            daysGrid.removeAll();
            YearMonth ym = shownMonth[0];
            String monthName = ym.getMonth().name().charAt(0)
                    + ym.getMonth().name().substring(1).toLowerCase(Locale.ENGLISH);
            lblMonthYear.setText(monthName + " " + ym.getYear());

            String[] dayNames = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
            for (String dn : dayNames) {
                JLabel hdr = new JLabel(dn, SwingConstants.CENTER);
                hdr.setFont(new Font("Segoe UI", Font.BOLD, 11));
                hdr.setForeground(THEME_MAROON);
                hdr.setOpaque(true);
                hdr.setBackground(THEME_PINK_HEADER);
                hdr.setPreferredSize(new Dimension(32, 22));
                daysGrid.add(hdr);
            }

            LocalDate firstDay = ym.atDay(1);
            int startOffset = firstDay.getDayOfWeek().getValue() % 7; // Sun=0 .. Sat=6
            for (int i = 0; i < startOffset; i++) {
                daysGrid.add(new JLabel(""));
            }

            LocalDate today = LocalDate.now();
            int len = ym.lengthOfMonth();
            for (int day = 1; day <= len; day++) {
                LocalDate cellDate = ym.atDay(day);
                JButton dayBtn = new JButton(String.valueOf(day));
                dayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                dayBtn.setMargin(new Insets(1, 1, 1, 1));
                dayBtn.setPreferredSize(new Dimension(32, 26));
                dayBtn.setFocusPainted(false);
                dayBtn.setContentAreaFilled(false);
                dayBtn.setOpaque(true);
                dayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                boolean isSelected = selectedDate != null && cellDate.equals(selectedDate);
                boolean isToday = cellDate.equals(today);
                if (isSelected) {
                    dayBtn.setBackground(THEME_SELECTED);
                    dayBtn.setForeground(Color.WHITE);
                    dayBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    dayBtn.setBorder(BorderFactory.createLineBorder(THEME_SELECTED, 1));
                } else if (isToday) {
                    dayBtn.setBackground(THEME_TODAY_BG);
                    dayBtn.setForeground(THEME_MAROON);
                    dayBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    dayBtn.setBorder(BorderFactory.createLineBorder(THEME_SELECTED, 1));
                } else {
                    dayBtn.setBackground(Color.WHITE);
                    dayBtn.setForeground(TEXT_DARK);
                    dayBtn.setBorder(BorderFactory.createLineBorder(new Color(235, 225, 230), 1));
                }

                dayBtn.addActionListener(e -> {
                    targetField.setText(cellDate.format(DATE_FORMATTER));
                    dialog.dispose();
                });
                daysGrid.add(dayBtn);
            }

            int totalCells = 7 + startOffset + len;
            for (int i = totalCells; i < 49; i++) {
                daysGrid.add(new JLabel(""));
            }

            daysGrid.revalidate();
            daysGrid.repaint();
            dialog.pack();
        };

        btnPrev.addActionListener(e -> {
            shownMonth[0] = shownMonth[0].minusMonths(1);
            rebuildGrid.run();
        });
        btnNext.addActionListener(e -> {
            shownMonth[0] = shownMonth[0].plusMonths(1);
            rebuildGrid.run();
        });
        btnToday.addActionListener(e -> {
            targetField.setText(LocalDate.now().format(DATE_FORMATTER));
            dialog.dispose();
        });
        btnClear.addActionListener(e -> {
            targetField.setText("");
            dialog.dispose();
        });
        btnClose.addActionListener(e -> dialog.dispose());

        container.add(navPanel, BorderLayout.NORTH);
        container.add(daysGrid, BorderLayout.CENTER);
        container.add(footerPanel, BorderLayout.SOUTH);
        dialog.setContentPane(container);

        rebuildGrid.run();
        Point loc = targetField.isShowing()
                ? targetField.getLocationOnScreen()
                : anchor.getLocationOnScreen();
        dialog.setLocation(loc.x, loc.y + targetField.getHeight() + 2);
        dialog.setVisible(true);
    }

    /**
     * Adds an inline clock trigger inside the target time text field so users can
     * select any time with a JSpinner time picker or type directly without changing layout.
     */
    public static void attachTimePicker(JTextField targetField) {
        targetField.setLayout(new BorderLayout());
        targetField.setBorder(BorderFactory.createCompoundBorder(
                targetField.getBorder(),
                BorderFactory.createEmptyBorder(2, 8, 2, 26)));
        targetField.setToolTipText("Enter time (e.g. 10:30 AM) or click clock to pick");

        JButton btnClock = createClockButton();
        btnClock.setPreferredSize(new Dimension(24, 24));
        btnClock.setToolTipText("Select appointment time");
        btnClock.addActionListener(e -> showTimeSpinnerPopup(targetField));
        targetField.add(btnClock, BorderLayout.EAST);

        // Allow stepping time cleanly by 15 minutes using Up/Down keys
        targetField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) {
                    LocalTime current = parseTimeOrNull(targetField.getText());
                    if (current == null) {
                        current = LocalTime.now();
                    }
                    LocalTime next = e.getKeyCode() == KeyEvent.VK_UP
                            ? current.plusMinutes(15)
                            : current.minusMinutes(15);
                    targetField.setText(next.format(TIME_FORMATTER));
                    e.consume();
                }
            }
        });
    }

    /**
     * Shows a popup with a JSpinner (SpinnerDateModel formatted as "hh:mm a").
     */
    public static void showTimeSpinnerPopup(JTextField targetField) {
        JSpinner spinner = createTimeSpinner(targetField.getText());

        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(Color.WHITE);
        popup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME_MAROON, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Select Time (hh:mm AM/PM)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(THEME_MAROON);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setBackground(Color.WHITE);
        JButton btnNow = createFooterButton("Now");
        JButton btnApply = createFooterButton("Apply");
        btnApply.setBackground(THEME_SELECTED);
        btnApply.setForeground(Color.WHITE);
        btnApply.setBorder(BorderFactory.createLineBorder(THEME_SELECTED, 1));

        btnNow.addActionListener(e -> {
            String nowStr = getCurrentTimeString();
            targetField.setText(nowStr);
            popup.setVisible(false);
        });
        btnApply.addActionListener(e -> {
            targetField.setText(readSpinnerTime(spinner));
            popup.setVisible(false);
        });

        buttons.add(btnNow);
        buttons.add(btnApply);

        panel.add(title, BorderLayout.NORTH);
        panel.add(spinner, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        popup.add(panel);
        popup.show(targetField, 0, targetField.getHeight() + 2);
    }

    /**
     * Creates a JSpinner configured for appointment times in "hh:mm a" format.
     */
    public static JSpinner createTimeSpinner(String initialTimeText) {
        LocalTime initial = parseTimeOrNull(initialTimeText);
        if (initial == null) {
            initial = LocalTime.now();
        }
        Date initDate = Date.from(initial.atDate(LocalDate.now())
                .atZone(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(initDate, null, null, Calendar.MINUTE);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "hh:mm a");
        spinner.setEditor(editor);
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spinner.setPreferredSize(new Dimension(145, 28));
        return spinner;
    }

    /**
     * Reads the selected time from a time JSpinner formatted as "hh:mm a".
     */
    public static String readSpinnerTime(JSpinner spinner) {
        Object val = spinner.getValue();
        if (val instanceof Date dateVal) {
            LocalTime t = dateVal.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
            return t.format(TIME_FORMATTER);
        }
        return getCurrentTimeString();
    }

    private static JButton createFlatHeaderButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(THEME_MAROON);
        btn.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static JButton createFooterButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(TEXT_DARK);
        btn.setBackground(THEME_PINK_BTN);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME_PINK_BORDER, 1),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static JButton createClockButton() {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int r = 6;
                g2.setColor(THEME_MAROON);
                g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                g2.drawLine(cx, cy, cx, cy - 4);
                g2.drawLine(cx, cy, cx + 3, cy + 1);
                g2.dispose();
            }
        };
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
