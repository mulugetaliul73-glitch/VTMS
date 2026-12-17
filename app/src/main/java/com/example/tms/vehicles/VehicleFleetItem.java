package com.example.tms.vehicles;

import androidx.annotation.DrawableRes;

public class VehicleFleetItem {
    private final String id;
    private final String registrationNumber;
    private final String make;
    private final String model;
    private final String fuelType;
    private final String status; // "Active" or "Inactive"
    private final String vehicleType; // Bus, Coaster, Hiace Van, Car, Motorcycle, Generator, Tractor, Ambulance
    private final String vehiclePassCode;
    @DrawableRes
    private final int imageResId;

    public VehicleFleetItem(
            String id,
            String registrationNumber,
            String make,
            String model,
            String fuelType,
            String status,
            String vehicleType,
            String vehiclePassCode,
            @DrawableRes int imageResId
    ) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.fuelType = fuelType;
        this.status = status;
        this.vehicleType = vehicleType;
        this.vehiclePassCode = vehiclePassCode;
        this.imageResId = imageResId;
    }

    public String getId() {
        return id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public String getFuelType() {
        return fuelType;
    }

    public String getStatus() {
        return status;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getVehiclePassCode() {
        return vehiclePassCode;
    }

    @DrawableRes
    public int getImageResId() {
        return imageResId;
    }

    public boolean matches(String searchQuery, String selectedType, String statusFilter) {
        if (selectedType != null && !selectedType.equals("All") && !vehicleType.equalsIgnoreCase(selectedType)) {
            return false;
        }
        if (statusFilter != null && !statusFilter.equals("All") && !status.equalsIgnoreCase(statusFilter)) {
            return false;
        }
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return true;
        }
        String q = searchQuery.trim().toLowerCase();
        return registrationNumber.toLowerCase().contains(q)
                || make.toLowerCase().contains(q)
                || model.toLowerCase().contains(q)
                || fuelType.toLowerCase().contains(q)
                || status.toLowerCase().contains(q)
                || vehicleType.toLowerCase().contains(q);
    }
}
