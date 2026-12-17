package com.example.tms.model;

public class OvertimeRecord {
    private int id;
    private int driverId;
    private String driverName;
    private String recordDate;
    private String scheduledStart;
    private String scheduledEnd;
    private String actualStart;
    private String actualEnd;
    private double totalHours;
    private double overtimeHours;
    private String status; // Regular or Overtime
    private String remarks;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getRecordDate() { return recordDate; }
    public void setRecordDate(String recordDate) { this.recordDate = recordDate; }

    public String getScheduledStart() { return scheduledStart; }
    public void setScheduledStart(String scheduledStart) { this.scheduledStart = scheduledStart; }

    public String getScheduledEnd() { return scheduledEnd; }
    public void setScheduledEnd(String scheduledEnd) { this.scheduledEnd = scheduledEnd; }

    public String getActualStart() { return actualStart; }
    public void setActualStart(String actualStart) { this.actualStart = actualStart; }

    public String getActualEnd() { return actualEnd; }
    public void setActualEnd(String actualEnd) { this.actualEnd = actualEnd; }

    public double getTotalHours() { return totalHours; }
    public void setTotalHours(double totalHours) { this.totalHours = totalHours; }

    public double getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(double overtimeHours) { this.overtimeHours = overtimeHours; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}