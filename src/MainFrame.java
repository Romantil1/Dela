import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class MainFrame extends JFrame {
    private TaskManager manager = new TaskManager();
    private CalendarPanel calendarPanel = new CalendarPanel();
    private DefaultListModel<Task> listModel = new DefaultListModel<>();
    private JList<Task> taskList = new JList<>(listModel);
    private JLabel dateLabel = new JLabel();
    private JCheckBox sortCheck = new JCheckBox("Сортировать по приоритету (сначала высокие)", true);

    public MainFrame() {
        setTitle("Календарь и Список дел");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        // Left: calendar
        calendarPanel.setDateSelectionListener(this::onDateSelected);
        add(calendarPanel, BorderLayout.WEST);
        calendarPanel.setPreferredSize(new Dimension(420, getHeight()));

        // Right: tasks for selected date
        JPanel right = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        updateDateLabel(calendarPanel.getSelectedDate());
        top.add(dateLabel, BorderLayout.CENTER);
        top.add(sortCheck, BorderLayout.SOUTH);
        right.add(top, BorderLayout.NORTH);

        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus){
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Task) {
                    Task t = (Task) value;
                    setText(t.getTitle() + " [" + t.getPriority() + "]");
                }
                return this;
            }
        });
        right.add(new JScrollPane(taskList), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Редактировать");
        JButton delBtn = new JButton("Удалить");
        JButton saveBtn = new JButton("Сохранить");
        JButton loadBtn = new JButton("Загрузить");
        buttons.add(addBtn); buttons.add(editBtn); buttons.add(delBtn);
        buttons.add(saveBtn); buttons.add(loadBtn);
        right.add(buttons, BorderLayout.SOUTH);

        add(right, BorderLayout.CENTER);

        // Actions
        addBtn.addActionListener(e -> addTask());
        delBtn.addActionListener(e -> deleteTask());
        editBtn.addActionListener(e -> editTask());
        saveBtn.addActionListener(e -> saveToFile());
        loadBtn.addActionListener(e -> loadFromFile());
        sortCheck.addActionListener(e -> refreshTaskList());

        // initial fill
        refreshTaskList();
    }

    private void onDateSelected(LocalDate date) {
        updateDateLabel(date);
        refreshTaskList();
    }

    private void updateDateLabel(LocalDate date) {
        dateLabel.setText("Задачи на " + date.toString());
    }

    private void refreshTaskList() {
        listModel.clear();
        LocalDate d = calendarPanel.getSelectedDate();
        List<Task> tasks;
        if (sortCheck.isSelected()) tasks = manager.getTasksForDateSorted(d);
        else tasks = manager.getTasksForDate(d);
        for (Task t : tasks) listModel.addElement(t);
    }

    private void addTask() {
        TaskDialog dlg = new TaskDialog(this, "Добавить задачу");
        dlg.setVisible(true);
        if (dlg.isOk()) {
            Task t = dlg.getTask();
            manager.addTask(t);
            refreshTaskList();
        }
    }

    private void editTask() {
        Task sel = taskList.getSelectedValue();
        if (sel == null) return;
        TaskDialog dlg = new TaskDialog(this, "Редактировать задачу");
        // preload fields
        dlg.titleField.setText(sel.getTitle());
        dlg.descArea.setText(sel.getDescription());
        java.util.Date d = java.util.Date.from(sel.getDate().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        dlg.dateSpinner.setValue(d);
        dlg.priorityBox.setSelectedItem(sel.getPriority());
        dlg.setVisible(true);
        if (dlg.isOk()) {
            Task updated = dlg.getTask();
            sel.setTitle(updated.getTitle());
            sel.setDescription(updated.getDescription());
            sel.setDate(updated.getDate());
            sel.setPriority(updated.getPriority());
            refreshTaskList();
        }
    }

    private void deleteTask() {
        Task sel = taskList.getSelectedValue();
        if (sel == null) return;
        int res = JOptionPane.showConfirmDialog(this, "Удалить задачу: " + sel.getTitle() + "?", "Подтвердите", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            manager.removeTask(sel);
            refreshTaskList();
        }
    }

    private void saveToFile() {
        JFileChooser fc = new JFileChooser();
        int res = fc.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                manager.saveToFile(f);
                JOptionPane.showMessageDialog(this, "Сохранено");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
            }
        }
    }

    private void loadFromFile() {
        JFileChooser fc = new JFileChooser();
        int res = fc.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                TaskManager nm = TaskManager.loadFromFile(f);
                this.manager = nm;
                refreshTaskList();
                JOptionPane.showMessageDialog(this, "Загружено");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
            }
        }
    }
}
