package com.example.tms.drivers;

import java.io.Serializable;

public class DriverProfileInfo implements Serializable {
    private final String id;
    private final String driverName;
    private final String licenseNumber;
    private final String phoneNumber;
    private final String joiningDate;
    private final String designation;
    private final String status;

    public DriverProfileInfo(
            String id,
            String driverName,
            String licenseNumber,
            String phoneNumber,
            String joiningDate,
            String designation,
            String status
    ) {
        this.id = id;
        this.driverName = driverName;
        this.licenseNumber = licenseNumber;
        this.phoneNumber = phoneNumber;
        this.joiningDate = joiningDate;
        this.designation = designation;
        this.status = status;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getJoiningDate() {
        return joiningDate;
    }

    public String getDesignationOrDash() {
        return (designation == null || designation.trim().isEmpty()) ? "-" : designation.trim();
    }

    public String getStatus() {
        return status;
    }
}
