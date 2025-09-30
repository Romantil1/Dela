import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CalendarPanel extends JPanel {
    private JTable table;
    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private DefaultTableModel model;
    private DateSelectionListener listener;

    public CalendarPanel() {
        setLayout(new BorderLayout());
        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();
        model = new DefaultTableModel(null, new String[]{"Пн","Вт","Ср","Чт","Пт","Сб","Вс"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(40);
        table.setCellSelectionEnabled(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                int c = table.columnAtPoint(e.getPoint());
                Object val = table.getValueAt(r, c);
                if (val != null) {
                    int day = Integer.parseInt(val.toString().split("<")[0].replaceAll("\\D","").trim());
                    selectedDate = LocalDate.of(currentMonth.getYear(), currentMonth.getMonthValue(), day);
                    if (listener != null) listener.dateSelected(selectedDate);
                    repaint();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        JButton prev = new JButton("<");
        JButton next = new JButton(">");
        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        updateMonthLabel(monthLabel);
        prev.addActionListener(e -> { currentMonth = currentMonth.minusMonths(1); updateMonthLabel(monthLabel); rebuild(); });
        next.addActionListener(e -> { currentMonth = currentMonth.plusMonths(1); updateMonthLabel(monthLabel); rebuild(); });
        top.add(prev, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(next, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        rebuild();
    }

    private void updateMonthLabel(JLabel lbl) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("MMMM yyyy");
        lbl.setText(currentMonth.getMonth().toString().substring(0,1).toUpperCase() + currentMonth.getMonth().toString().substring(1).toLowerCase() + " " + currentMonth.getYear());
    }

    private void rebuild() {
        model.setRowCount(0);
        YearMonth ym = currentMonth;
        LocalDate first = ym.atDay(1);
        int start = (first.getDayOfWeek().getValue() % 7); // Monday=1 -> 1%7=1 -> start=1 -> we need Monday=0, adjust
        start = (first.getDayOfWeek().getValue() + 6) % 7; // now Monday=0..Sunday=6
        int days = ym.lengthOfMonth();
        int day = 1;
        for (int row = 0; row < 6; row++) {
            Object[] cells = new Object[7];
            for (int col = 0; col < 7; col++) {
                if (row == 0 && col < start) {
                    cells[col] = null;
                } else if (day > days) {
                    cells[col] = null;
                } else {
                    String s = String.valueOf(day);
                    // mark today
                    java.time.LocalDate d = java.time.LocalDate.of(ym.getYear(), ym.getMonth(), day);
                    if (d.equals(LocalDate.now())) s += " (сег.)";
                    cells[col] = "<html><b>" + s + "</b></html>";
                    day++;
                }
            }
            model.addRow(cells);
        }
    }

    public void setDateSelectionListener(DateSelectionListener l) { this.listener = l; }

    public interface DateSelectionListener {
        void dateSelected(java.time.LocalDate date);
    }

    public LocalDate getSelectedDate() { return selectedDate; }
}
