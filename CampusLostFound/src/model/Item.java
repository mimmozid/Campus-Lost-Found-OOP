package model;

import java.io.Serializable;

public class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int itemId;
    private String name;
    private String description;
    private String location;
    private Date reportDate;
    private ItemStatus status;
    private String reporterId;   // the Student who reported this item

    public Item(int itemId, String name, String description, String location,
                Date reportDate, ItemStatus status, String reporterId) {
        this.itemId = itemId;
        this.name = name;
        this.description = description;
        this.location = location;
        this.reportDate = reportDate;
        this.status = status;
        this.reporterId = reporterId;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Date getReportDate() { return reportDate; }
    public ItemStatus getStatus() { return status; }
    public String getReporterId() { return reporterId; }

    public void setStatus(ItemStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "#" + itemId + " - " + name + " (" + status + ")";
    }
}
