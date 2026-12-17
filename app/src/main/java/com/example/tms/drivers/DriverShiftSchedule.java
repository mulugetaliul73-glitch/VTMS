package com.example.tms.drivers;

import java.io.Serializable;

public class DriverShiftSchedule implements Serializable {
    private final String id;
    private final String driverName;
    private final String licenseNumber;
    private final String date;
    private final String shiftStart;
    private final String shiftEnd;
    private final String route;

    public DriverShiftSchedule(
            String id,
            String driverName,
            String licenseNumber,
            String date,
            String shiftStart,
            String shiftEnd,
            String route
    ) {
        this.id = id;
        this.driverName = driverName;
        this.licenseNumber = licenseNumber;
        this.date = date;
        this.shiftStart = shiftStart;
        this.shiftEnd = shiftEnd;
        this.route = route;
    }

    public String getId() {
        return id;
    }

    public String getDriverName() {
        return driverName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getDate() {
        return date;
    }

    public String getShiftStart() {
        return shiftStart;
    }

    public String getShiftEnd() {
        return shiftEnd;
    }

    public String getRoute() {
        return route;
    }
}
