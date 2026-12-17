package com.example.tms.vehicles;

import androidx.annotation.DrawableRes;

public class VehicleRecord {
    private final String id;
    private final String registrationNumber;
    private final String makeAndModel;
    private final String fuelType;
    private final String status;
    private final String vehiclePassCode;
    @DrawableRes
    private final int imageResId;

    public VehicleRecord(
            String id,
            String registrationNumber,
            String makeAndModel,
            String fuelType,
            String status,
            String vehiclePassCode,
            @DrawableRes int imageResId
    ) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.makeAndModel = makeAndModel;
        this.fuelType = fuelType;
        this.status = status;
        this.vehiclePassCode = vehiclePassCode;
        this.imageResId = imageResId;
    }

    public String getId() {
        return id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getMakeAndModel() {
        return makeAndModel;
    }

    public String getFuelType() {
        return fuelType;
    }

    public String getStatus() {
        return status;
    }

    public String getVehiclePassCode() {
        return vehiclePassCode;
    }

    @DrawableRes
    public int getImageResId() {
        return imageResId;
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return registrationNumber.toLowerCase().contains(q)
                || makeAndModel.toLowerCase().contains(q)
                || fuelType.toLowerCase().contains(q)
                || status.toLowerCase().contains(q)
                || vehiclePassCode.toLowerCase().contains(q);
    }
}
