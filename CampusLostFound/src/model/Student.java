package model;

import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String studentId;
    private String name;
    private String department;
    private String phone;

    public Student(String studentId, String name, String department, String phone) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.phone = phone;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}
