package com.example.tms.vehicles;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.io.Serializable;

public class VehicleDetailInfo implements Serializable {
    private final String registrationNumber;
    private final String make;
    private final String model;
    private final String type;
    private final String fuelType;
    private final String capacity;
    private final String status;
    @Nullable
    private final String imageUri;
    @DrawableRes
    private final int fallbackImageRes;
    private final String engineNumber;
    private final String chassisNumber;
    private final String purchaseDate;
    private final String ownerName;
    @Nullable
    private final String remarks;

    public VehicleDetailInfo(
            String registrationNumber,
            String make,
            String model,
            String type,
            String fuelType,
            String capacity,
            String status,
            @Nullable String imageUri,
            @DrawableRes int fallbackImageRes,
            String engineNumber,
            String chassisNumber,
            String purchaseDate,
            String ownerName,
            @Nullable String remarks
    ) {
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.type = type;
        this.fuelType = fuelType;
        this.capacity = capacity;
        this.status = status;
        this.imageUri = imageUri;
        this.fallbackImageRes = fallbackImageRes;
        this.engineNumber = engineNumber;
        this.chassisNumber = chassisNumber;
        this.purchaseDate = purchaseDate;
        this.ownerName = ownerName;
        this.remarks = remarks;
    }

    public String getRegistrationNumber() {
        return valueOrDash(registrationNumber);
    }

    public String getMake() {
        return valueOrDash(make);
    }

    public String getModel() {
        return valueOrDash(model);
    }

    public String getType() {
        return valueOrDash(type);
    }

    public String getFuelType() {
        return valueOrDash(fuelType);
    }

    public String getCapacity() {
        return valueOrDash(capacity);
    }

    public String getStatus() {
        return valueOrDash(status);
    }

    @Nullable
    public String getImageUri() {
        return imageUri;
    }

    @DrawableRes
    public int getFallbackImageRes() {
        return fallbackImageRes;
    }

    public String getEngineNumber() {
        return valueOrDash(engineNumber);
    }

    public String getChassisNumber() {
        return valueOrDash(chassisNumber);
    }

    public String getPurchaseDate() {
        return valueOrDash(purchaseDate);
    }

    public String getOwnerName() {
        return valueOrDash(ownerName);
    }

    public String getRemarksOrDash() {
        return valueOrDash(remarks);
    }

    private static String valueOrDash(@Nullable String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "-";
        }
        return raw.trim();
    }
}
