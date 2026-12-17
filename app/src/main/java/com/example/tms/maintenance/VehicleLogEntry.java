package com.example.tms.maintenance;

import java.io.Serializable;

public class VehicleLogEntry implements Serializable {
    private int id;
    private String vehicleReg;
    private String logDate;
    private String vendorName;
    private String logType; // Fuel, Repair, Engine Oil, Tyres, Battery
    private String quantityOrOdometer;
    private double totalCost;
    private String details;

    public VehicleLogEntry(int id, String vehicleReg, String logDate, String vendorName,
                           String logType, String quantityOrOdometer, double totalCost, String details) {
        this.id = id;
        this.vehicleReg = vehicleReg;
        this.logDate = logDate;
        this.vendorName = vendorName;
        this.logType = logType;
        this.quantityOrOdometer = quantityOrOdometer;
        this.totalCost = totalCost;
        this.details = details;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getVehicleReg() { return vehicleReg; }
    public void setVehicleReg(String vehicleReg) { this.vehicleReg = vehicleReg; }

    public String getLogDate() { return logDate; }
    public void setLogDate(String logDate) { this.logDate = logDate; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getLogType() { return logType; }
    public void setLogType(String logType) { this.logType = logType; }

    public String getQuantityOrOdometer() { return quantityOrOdometer; }
    public void setQuantityOrOdometer(String quantityOrOdometer) { this.quantityOrOdometer = quantityOrOdometer; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
