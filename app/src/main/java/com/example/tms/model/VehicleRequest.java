package com.example.tms.model;

public class VehicleRequest {
    private String requestId;
    private String requesterId;
    private String purpose;
    private String destination;
    private boolean isOutsideMultan;
    private String status; // PENDING_TO, PENDING_CTC, PENDING_VC, APPROVED, REJECTED

    public VehicleRequest() {}

    public VehicleRequest(String requestId, String requesterId, String purpose, String destination, boolean isOutsideMultan, String status) {
        this.requestId = requestId;
        this.requesterId = requesterId;
        this.purpose = purpose;
        this.destination = destination;
        this.isOutsideMultan = isOutsideMultan;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public String getRequesterId() { return requesterId; }
    public String getPurpose() { return purpose; }
    public String getDestination() { return destination; }
    public boolean isOutsideMultan() { return isOutsideMultan; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
