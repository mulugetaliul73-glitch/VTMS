package com.example.tms.drivers;

import java.io.Serializable;

public class DriverOvertimeRecord implements Serializable {
    private final String id;
    private final String driverName;
    private final String date;
    private final double scheduledHours;
    private final double actualHours;
    private final double overtimeHours;
    private final String status;

    public DriverOvertimeRecord(
            String id,
            String driverName,
            String date,
            double scheduledHours,
            double actualHours,
            double overtimeHours,
            String status
    ) {
        this.id = id;
        this.driverName = driverName;
        this.date = date;
        this.scheduledHours = scheduledHours;
        this.actualHours = actualHours;
        this.overtimeHours = overtimeHours;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getDriverName() {
        return driverName;
    }

    public String getDate() {
        return date;
    }

    public double getScheduledHours() {
        return scheduledHours;
    }

    public double getActualHours() {
        return actualHours;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public String getStatus() {
        return status;
    }
}
