package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import data.DataStore;
import model.Item;
import model.ItemStatus;
import model.Student;

public class ItemForm extends BaseForm {
    private final JTextField name = new JTextField(16);
    private final JTextField description = new JTextField(16);
    private final JTextField location = new JTextField(16);
    private final DatePicker date = new DatePicker();
    private final EnumRadioGroup<ItemStatus> status = new EnumRadioGroup<>(ItemStatus.values());
    private final JComboBox<Student> reporter = new JComboBox<>();

    public ItemForm(DataStore store) {
        super(store, "Item", "Item ID", "Name", "Description", "Location", "Date", "Status", "Reported By");
        addField("Item name", name);
        addField("Description", description);
        addField("Location", location);
        addField("Date", date);
        addField("Status", status);
        addField("Reported by", reporter);
    }

    private Item readForm(int itemId) {
        Student s = (Student) reporter.getSelectedItem();
        return new Item(itemId, name.getText().trim(), description.getText().trim(),
                location.getText().trim(), date.getDate(), status.getValue(),
                s == null ? "" : s.getStudentId());
    }

    @Override
    protected void reloadChoices() {
        reporter.removeAllItems();
        for (Student s : store.getStudents()) {
            reporter.addItem(s);
        }
    }

    @Override
    protected List<Object[]> rows() {
        List<Object[]> rows = new ArrayList<>();
        for (Item i : store.getItems()) {
            rows.add(new Object[] {i.getItemId(), i.getName(), i.getDescription(), i.getLocation(),
                    i.getReportDate(), i.getStatus(), store.findStudent(i.getReporterId()).getName()});
        }
        return rows;
    }

    @Override
    protected void fillForm(Object key) {
        Item i = store.findItem((Integer) key);
        name.setText(i.getName());
        description.setText(i.getDescription());
        location.setText(i.getLocation());
        date.setDate(i.getReportDate());
        status.setValue(i.getStatus());
        reporter.setSelectedItem(store.findStudent(i.getReporterId()));
    }

    @Override
    protected void resetFields() {
        name.setText("");
        description.setText("");
        location.setText("");
        date.setDate(model.Date.today());
        status.setValue(ItemStatus.LOST);
        reporter.setSelectedIndex(-1);
    }

    @Override
    protected void addRecord() {
        store.addItem(readForm(store.nextItemId()));
    }

    @Override
    protected void updateRecord(Object key) {
        store.updateItem(readForm((Integer) key));
    }

    @Override
    protected void deleteRecord(Object key) {
        store.deleteItem((Integer) key);
    }
}
