package data;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.*;

/**
 * Holds all records, checks the rules, and saves each list to its own file
 * using object serialization.
 */
public class DataStore {
    private final File studentFile;
    private final File itemFile;
    private final File claimFile;

    private final ArrayList<Student> students;
    private final ArrayList<Item> items;
    private final ArrayList<Claim> claims;

    public DataStore(String folderName) throws IOException, ClassNotFoundException {
        File folder = new File(folderName);
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Cannot create folder " + folder.getAbsolutePath());
        }
        studentFile = new File(folder, "students.dat");
        itemFile = new File(folder, "items.dat");
        claimFile = new File(folder, "claims.dat");

        students = load(studentFile);
        items = load(itemFile);
        claims = load(claimFile);
    }

    // ---------- serialization ----------

    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> load(File file) throws IOException, ClassNotFoundException {
        if (!file.exists()) {
            return new ArrayList<>();   // first run: no file yet
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<T>) in.readObject();
        }
    }

    private static <T> void save(File file, ArrayList<T> list) {
        // write to a temporary file first, so a crash cannot damage the old data
        File temp = new File(file.getPath() + ".tmp");
        try {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
                out.writeObject(list);
            }
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save " + file.getName(), e);
        }
    }

    // ---------- reading ----------

    public List<Student> getStudents() { return Collections.unmodifiableList(students); }
    public List<Item> getItems() { return Collections.unmodifiableList(items); }
    public List<Claim> getClaims() { return Collections.unmodifiableList(claims); }

    public Student findStudent(String id) {
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    public Item findItem(int id) {
        for (Item i : items) {
            if (i.getItemId() == id) return i;
        }
        return null;
    }

    public Claim findClaim(int id) {
        for (Claim c : claims) {
            if (c.getClaimId() == id) return c;
        }
        return null;
    }

    public int nextItemId() {
        int max = 0;
        for (Item i : items) max = Math.max(max, i.getItemId());
        return max + 1;
    }

    public int nextClaimId() {
        int max = 0;
        for (Claim c : claims) max = Math.max(max, c.getClaimId());
        return max + 1;
    }

    // ---------- students ----------

    public void addStudent(Student s) {
        checkStudent(s);
        require(findStudent(s.getStudentId()) == null, "This student ID already exists.");
        students.add(s);
        save(studentFile, students);
    }

    public void updateStudent(Student s) {
        checkStudent(s);
        Student old = findStudent(s.getStudentId());
        require(old != null, "Student not found. The ID cannot be changed.");
        students.set(students.indexOf(old), s);
        save(studentFile, students);
    }

    public void deleteStudent(String id) {
        for (Item i : items) {
            require(!i.getReporterId().equalsIgnoreCase(id),
                    "This student has reported items. Delete those first.");
        }
        for (Claim c : claims) {
            require(!c.getStudentId().equalsIgnoreCase(id),
                    "This student has claims. Delete those first.");
        }
        students.remove(findStudent(id));
        save(studentFile, students);
    }

    private void checkStudent(Student s) {
        require(!s.getStudentId().isEmpty(), "Student ID is required.");
        require(!s.getName().isEmpty(), "Name is required.");
        require(s.getPhone().matches("\\+?[0-9]{7,15}"), "Phone must be 7 to 15 digits.");
    }

    // ---------- items ----------

    public void addItem(Item item) {
        checkItem(item);
        items.add(item);
        save(itemFile, items);
    }

    public void updateItem(Item item) {
        checkItem(item);
        Item old = findItem(item.getItemId());
        require(old != null, "Item not found.");
        for (Claim c : claims) {
            if (c.getItemId() != item.getItemId()) continue;
            require(item.getStatus() != ItemStatus.LOST,
                    "This item has claims, so it cannot be marked Lost.");
            require(c.getStatus() != ClaimStatus.APPROVED || item.getStatus() == ItemStatus.RETURNED,
                    "A claim is approved, so the status must stay Returned.");
            require(!c.getStudentId().equalsIgnoreCase(item.getReporterId()),
                    "The reporter cannot be a student who claimed this item.");
            require(item.getReportDate().compareTo(c.getClaimDate()) <= 0,
                    "Report date cannot be after a claim date.");
        }
        items.set(items.indexOf(old), item);
        save(itemFile, items);
    }

    public void deleteItem(int id) {
        for (Claim c : claims) {
            require(c.getItemId() != id, "This item has claims. Delete those first.");
        }
        items.remove(findItem(id));
        save(itemFile, items);
    }

    private void checkItem(Item item) {
        require(!item.getName().isEmpty(), "Item name is required.");
        require(!item.getLocation().isEmpty(), "Location is required.");
        require(findStudent(item.getReporterId()) != null, "Select the reporting student.");
        require(item.getReportDate().compareTo(Date.today()) <= 0, "Date cannot be in the future.");
    }

    // ---------- claims ----------

    public void addClaim(Claim claim) {
        checkClaim(claim, null);
        claims.add(claim);
        applyClaim(claim, null);
    }

    public void updateClaim(Claim claim) {
        Claim old = findClaim(claim.getClaimId());
        require(old != null, "Claim not found.");
        checkClaim(claim, old);
        claims.set(claims.indexOf(old), claim);
        applyClaim(claim, old);
    }

    public void deleteClaim(int id) {
        Claim old = findClaim(id);
        require(old != null, "Claim not found.");
        claims.remove(old);
        releaseItem(old);
        save(claimFile, claims);
        save(itemFile, items);
    }

    private void checkClaim(Claim claim, Claim old) {
        Item item = findItem(claim.getItemId());
        require(item != null, "Select an item.");
        require(findStudent(claim.getStudentId()) != null, "Select a student.");
        require(!claim.getProof().isEmpty(), "Proof of ownership is required.");
        require(!item.getReporterId().equalsIgnoreCase(claim.getStudentId()),
                "A student cannot claim an item that they reported.");
        require(claim.getClaimDate().compareTo(item.getReportDate()) >= 0,
                "Claim date cannot be before the item's report date.");
        require(claim.getClaimDate().compareTo(Date.today()) <= 0, "Date cannot be in the future.");

        boolean sameItem = old != null && old.getItemId() == claim.getItemId();
        require(sameItem || item.getStatus() == ItemStatus.FOUND, "Only Found items can be claimed.");

        for (Claim other : claims) {
            if (other == old || other.getItemId() != claim.getItemId()) continue;
            require(!other.getStudentId().equalsIgnoreCase(claim.getStudentId()),
                    "This student has already claimed this item.");
            require(claim.getStatus() != ClaimStatus.APPROVED || other.getStatus() != ClaimStatus.APPROVED,
                    "Another claim for this item is already approved.");
        }
    }

    /** Keeps the item's status in step with its claims, then saves both files. */
    private void applyClaim(Claim claim, Claim old) {
        if (old != null) {
            releaseItem(old);
        }
        if (claim.getStatus() == ClaimStatus.APPROVED) {
            findItem(claim.getItemId()).setStatus(ItemStatus.RETURNED);
            for (Claim other : claims) {
                if (other != claim && other.getItemId() == claim.getItemId()
                        && other.getStatus() == ClaimStatus.PENDING) {
                    other.setStatus(ClaimStatus.REJECTED);
                }
            }
        }
        save(claimFile, claims);
        save(itemFile, items);
    }

    /** If an approved claim is changed or removed, the item is Found again. */
    private void releaseItem(Claim old) {
        if (old.getStatus() == ClaimStatus.APPROVED) {
            findItem(old.getItemId()).setStatus(ItemStatus.FOUND);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
