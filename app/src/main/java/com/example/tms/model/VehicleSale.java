package com.example.tms.model;

public class VehicleSale {
    private String saleId;
    private String vehicleId;
    private double salePrice;
    private String buyerName;
    private String saleDate;
    private String notes;

    public VehicleSale() {}

    public VehicleSale(String saleId, String vehicleId, double salePrice, String buyerName, String saleDate, String notes) {
        this.saleId = saleId;
        this.vehicleId = vehicleId;
        this.salePrice = salePrice;
        this.buyerName = buyerName;
        this.saleDate = saleDate;
        this.notes = notes;
    }

    public String getSaleId() { return saleId; }
    public String getVehicleId() { return vehicleId; }
    public double getSalePrice() { return salePrice; }
    public String getBuyerName() { return buyerName; }
    public String getSaleDate() { return saleDate; }
    public String getNotes() { return notes; }

    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public void setSalePrice(double salePrice) { this.salePrice = salePrice; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    public void setSaleDate(String saleDate) { this.saleDate = saleDate; }
    public void setNotes(String notes) { this.notes = notes; }
}
