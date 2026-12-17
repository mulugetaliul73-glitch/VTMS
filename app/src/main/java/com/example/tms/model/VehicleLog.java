package com.example.tms.model;

public class VehicleLog {
    private String logId;
    private String vehicleId;
    private String logType; // FUEL, REPAIR, ENGINE_OIL, TYRES, BATTERY
    private double cost;
    private int odometerReading;
    private boolean isFlagged;
    private String remarks;

    public VehicleLog() {}

    public VehicleLog(String logId, String vehicleId, String logType, double cost, int odometerReading, boolean isFlagged, String remarks) {
        this.logId = logId;
        this.vehicleId = vehicleId;
        this.logType = logType;
        this.cost = cost;
        this.odometerReading = odometerReading;
        this.isFlagged = isFlagged;
        this.remarks = remarks;
    }

    public String getLogId() { return logId; }
    public String getVehicleId() { return vehicleId; }
    public String getLogType() { return logType; }
    public double getCost() { return cost; }
    public int getOdometerReading() { return odometerReading; }
    public boolean isFlagged() { return isFlagged; }
    public String getRemarks() { return remarks; }
}
