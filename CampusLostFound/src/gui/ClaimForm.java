package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import data.DataStore;
import model.Claim;
import model.ClaimStatus;
import model.Date;
import model.Item;
import model.ItemStatus;
import model.Student;

public class ClaimForm extends BaseForm {
    private final JComboBox<Item> item = new JComboBox<>();
    private final JComboBox<Student> student = new JComboBox<>();
    private final DatePicker date = new DatePicker();
    private final JTextField proof = new JTextField(16);
    private final EnumRadioGroup<ClaimStatus> status = new EnumRadioGroup<>(ClaimStatus.values());

    public ClaimForm(DataStore store) {
        super(store, "Claim", "Claim ID", "Item", "Claimed By", "Date", "Proof", "Status");
        addField("Item", item);
        addField("Claimed by", student);
        addField("Claim date", date);
        addField("Proof of ownership", proof);
        addField("Status", status);
    }

    private Claim readForm(int claimId) {
        Item i = (Item) item.getSelectedItem();
        Student s = (Student) student.getSelectedItem();
        return new Claim(claimId, i == null ? 0 : i.getItemId(), s == null ? "" : s.getStudentId(),
                date.getDate(), proof.getText().trim(), status.getValue());
    }

    @Override
    protected void reloadChoices() {
        item.removeAllItems();
        for (Item i : store.getItems()) {
            if (i.getStatus() != ItemStatus.LOST) {
                item.addItem(i);
            }
        }
        student.removeAllItems();
        for (Student s : store.getStudents()) {
            student.addItem(s);
        }
    }

    @Override
    protected List<Object[]> rows() {
        List<Object[]> rows = new ArrayList<>();
        for (Claim c : store.getClaims()) {
            rows.add(new Object[] {c.getClaimId(), store.findItem(c.getItemId()).getName(),
                    store.findStudent(c.getStudentId()).getName(), c.getClaimDate(),
                    c.getProof(), c.getStatus()});
        }
        return rows;
    }

    @Override
    protected void fillForm(Object key) {
        Claim c = store.findClaim((Integer) key);
        item.setSelectedItem(store.findItem(c.getItemId()));
        student.setSelectedItem(store.findStudent(c.getStudentId()));
        date.setDate(c.getClaimDate());
        proof.setText(c.getProof());
        status.setValue(c.getStatus());
    }

    @Override
    protected void resetFields() {
        item.setSelectedIndex(-1);
        student.setSelectedIndex(-1);
        date.setDate(Date.today());
        proof.setText("");
        status.setValue(ClaimStatus.PENDING);
    }

    @Override
    protected void addRecord() {
        store.addClaim(readForm(store.nextClaimId()));
    }

    @Override
    protected void updateRecord(Object key) {
        store.updateClaim(readForm((Integer) key));
    }

    @Override
    protected void deleteRecord(Object key) {
        store.deleteClaim((Integer) key);
    }
}
