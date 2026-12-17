package com.example.tms.model;

public class Driver {
    private String driverId;
    private String fullName;
    private String cnic;
    private String licenseNumber;
    private String phoneNumber;
    private String status;

    public Driver() {}

    public Driver(String driverId, String fullName, String cnic, String licenseNumber, String phoneNumber, String status) {
        this.driverId = driverId;
        this.fullName = fullName;
        this.cnic = cnic;
        this.licenseNumber = licenseNumber;
        this.phoneNumber = phoneNumber;
        this.status = status;
    }

    public String getDriverId() { return driverId; }
    public String getFullName() { return fullName; }
    public String getCnic() { return cnic; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getStatus() { return status; }
}
