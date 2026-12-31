package gui;

import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import data.DataStore;

/**
 * Everything the three forms share: input fields, buttons, search box and JTable.
 * The first table column is always the record's ID.
 */
public abstract class BaseForm extends JPanel {
    protected final DataStore store;
    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JTextField search = new JTextField(20);
    private int fieldRow = 0;

    protected BaseForm(DataStore store, String title, String... columns) {
        super(new BorderLayout(10, 10));
        this.store = store;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {   // so numbers and dates sort correctly
                return getRowCount() == 0 ? Object.class : getValueAt(0, column).getClass();
            }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            Object id = selectedId();
            if (!e.getValueIsAdjusting() && id != null) {
                fillForm(id);
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(button("Add", () -> perform(this::addRecord)));
        buttons.add(button("Update", this::onUpdate));
        buttons.add(button("Delete", this::onDelete));
        buttons.add(button("Clear", this::clearForm));

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder(title));
        left.add(fields, BorderLayout.NORTH);
        left.add(buttons, BorderLayout.SOUTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(search);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        JPanel right = new JPanel(new BorderLayout());
        right.add(searchBar, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    // ---------- used by the subclasses ----------

    protected void addField(String label, JComponent input) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fieldRow++;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        fields.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        fields.add(input, c);
    }

    protected abstract List<Object[]> rows();
    protected abstract void fillForm(Object id);
    protected abstract void resetFields();
    protected abstract void addRecord();
    protected abstract void updateRecord(Object id);
    protected abstract void deleteRecord(Object id);

    /** Forms with combo boxes override this. */
    protected void reloadChoices() {
    }

    // ---------- common behaviour ----------

    /** Reloads the form from the data store. */
    public void refresh() {
        reloadChoices();
        model.setRowCount(0);
        for (Object[] row : rows()) {
            model.addRow(row);
        }
        clearForm();
    }

    private void clearForm() {
        table.clearSelection();
        resetFields();
    }

    private Object selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void onUpdate() {
        Object id = selectedId();
        if (id == null) {
            message("Select a row in the table first.");
        } else {
            perform(() -> updateRecord(id));
        }
    }

    private void onDelete() {
        Object id = selectedId();
        if (id == null) {
            message("Select a row in the table first.");
        } else if (JOptionPane.showConfirmDialog(this, "Delete record " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            perform(() -> deleteRecord(id));
        }
    }

    /** Runs an action; shows the reason if it is not allowed. */
    private void perform(Runnable action) {
        try {
            action.run();
            refresh();
        } catch (RuntimeException ex) {
            message(ex.getMessage());
        }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    private void filter() {
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText().trim())));
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }
}
