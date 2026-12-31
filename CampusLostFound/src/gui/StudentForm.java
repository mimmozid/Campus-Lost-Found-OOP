package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import data.DataStore;
import model.Student;

public class StudentForm extends BaseForm {
    private final JTextField id = new JTextField(16);
    private final JTextField name = new JTextField(16);
    private final JComboBox<String> department =
            new JComboBox<>(new String[] {"SWE", "CSE", "EEE", "BBA", "English", "Law", "Other"});
    private final JTextField phone = new JTextField(16);

    public StudentForm(DataStore store) {
        super(store, "Student", "Student ID", "Name", "Department", "Phone");
        addField("Student ID", id);
        addField("Name", name);
        addField("Department", department);
        addField("Phone", phone);
    }

    private Student readForm() {
        return new Student(id.getText().trim(), name.getText().trim(),
                (String) department.getSelectedItem(), phone.getText().trim());
    }

    @Override
    protected List<Object[]> rows() {
        List<Object[]> rows = new ArrayList<>();
        for (Student s : store.getStudents()) {
            rows.add(new Object[] {s.getStudentId(), s.getName(), s.getDepartment(), s.getPhone()});
        }
        return rows;
    }

    @Override
    protected void fillForm(Object key) {
        Student s = store.findStudent((String) key);
        id.setText(s.getStudentId());
        id.setEditable(false);   // an ID never changes
        name.setText(s.getName());
        department.setSelectedItem(s.getDepartment());
        phone.setText(s.getPhone());
    }

    @Override
    protected void resetFields() {
        id.setText("");
        id.setEditable(true);
        name.setText("");
        department.setSelectedIndex(0);
        phone.setText("");
    }

    @Override
    protected void addRecord() {
        store.addStudent(readForm());
    }

    @Override
    protected void updateRecord(Object key) {
        store.updateStudent(readForm());
    }

    @Override
    protected void deleteRecord(Object key) {
        store.deleteStudent((String) key);
    }
}
