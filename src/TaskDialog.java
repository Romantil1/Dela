import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class TaskDialog extends JDialog {
    public boolean ok = false;
    public JTextField titleField = new JTextField(20);
    public JTextArea descArea = new JTextArea(6, 20);
    public JSpinner dateSpinner;
    public JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());

    public TaskDialog(Frame owner, String title) {
        super(owner, title, true);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4,4,4,4);
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Заголовок:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        form.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        form.add(new JLabel("Описание:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        form.add(new JScrollPane(descArea), gbc);

        gbc.gridx = 0; gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Дата:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        Date today = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        dateSpinner = new JSpinner(new SpinnerDateModel(today, null, null, java.util.Calendar.DAY_OF_MONTH));
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        form.add(dateSpinner, gbc);

        gbc.gridx = 0; gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Приоритет:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        form.add(priorityBox, gbc);

        add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel();
        JButton okBtn = new JButton("OK");
        JButton cancelBtn = new JButton("Отмена");
        okBtn.addActionListener(e -> { ok = true; setVisible(false); });
        cancelBtn.addActionListener(e -> { ok = false; setVisible(false); });
        btns.add(okBtn);
        btns.add(cancelBtn);
        add(btns, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }

    public boolean isOk() { return ok; }

    public Task getTask() {
        String title = titleField.getText().trim();
        String desc = descArea.getText().trim();
        Date d = (Date) dateSpinner.getValue();
        LocalDate ld = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Priority p = (Priority) priorityBox.getSelectedItem();
        return new Task(title, desc, ld, p);
    }
}
