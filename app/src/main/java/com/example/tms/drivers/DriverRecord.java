package com.example.tms.drivers;

import java.io.Serializable;

public class DriverRecord implements Serializable {
    private final String id;
    private final String staffType;
    private final String driverName;
    private final String licenseNumber;
    private final String designation;
    private final String status;
    private final String driverSchedule;
    private final double overtimeHours;

    public DriverRecord(
            String id,
            String staffType,
            String driverName,
            String licenseNumber,
            String designation,
            String status,
            String driverSchedule,
            double overtimeHours
    ) {
        this.id = id;
        this.staffType = staffType;
        this.driverName = driverName;
        this.licenseNumber = licenseNumber;
        this.designation = designation;
        this.status = status;
        this.driverSchedule = driverSchedule;
        this.overtimeHours = overtimeHours;
    }

    public String getId() {
        return id;
    }

    public String getStaffType() {
        return staffType;
    }

    public String getDriverName() {
        return driverName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getDesignation() {
        return designation;
    }

    public String getStatus() {
        return status;
    }

    public String getDriverSchedule() {
        return driverSchedule;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return driverName.toLowerCase().contains(q)
                || licenseNumber.toLowerCase().contains(q)
                || designation.toLowerCase().contains(q)
                || status.toLowerCase().contains(q)
                || driverSchedule.toLowerCase().contains(q);
    }
}
