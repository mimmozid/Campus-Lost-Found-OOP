package model;

public enum ItemStatus {
    LOST("Lost"),
    FOUND("Found"),
    RETURNED("Returned");

    private final String label;

    ItemStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
