package com.example.tms.model;

public class InventoryItem {
    private String itemId;
    private String itemName;
    private String category;
    private int quantity;
    private double unitPrice;
    private String status; // USED, UNUSED

    public InventoryItem() {}

    public InventoryItem(String itemId, String itemName, String category, int quantity, double unitPrice, String status) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = status;
    }

    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public String getStatus() { return status; }
}
