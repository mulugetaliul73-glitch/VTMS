package com.example.tms.vehicles;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.Serializable;

public class BusDetailsRecord implements Serializable {
    private final String vehicleType;
    private final String registrationNumber;
    private final String make;
    private final String model;
    private final String fuelType;
    private final int seatingCapacity;
    private final String chassisNumber;
    private final String engineNumber;
    private final String purchaseDate;
    private final String status;
    @Nullable
    private final String imageUriString;

    public BusDetailsRecord(
            String vehicleType,
            String registrationNumber,
            String make,
            String model,
            String fuelType,
            int seatingCapacity,
            String chassisNumber,
            String engineNumber,
            String purchaseDate,
            String status,
            @Nullable Uri imageUri
    ) {
        this.vehicleType = vehicleType;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.fuelType = fuelType;
        this.seatingCapacity = seatingCapacity;
        this.chassisNumber = chassisNumber;
        this.engineNumber = engineNumber;
        this.purchaseDate = purchaseDate;
        this.status = status;
        this.imageUriString = imageUri != null ? imageUri.toString() : null;
    }

    public String getVehicleType() {
        return vehicleType;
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

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public String getChassisNumber() {
        return chassisNumber;
    }

    public String getEngineNumber() {
        return engineNumber;
    }

    public String getPurchaseDate() {
        return purchaseDate;
    }

    public String getStatus() {
        return status;
    }

    @Nullable
    public String getImageUriString() {
        return imageUriString;
    }
}
