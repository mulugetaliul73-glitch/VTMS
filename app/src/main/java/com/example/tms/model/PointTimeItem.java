package com.example.tms.model;

public class PointTimeItem {
    private int id;
    private int areaId;
    private String areaName;
    private int stopId;
    private String stopName;
    private int routeId;
    private String routeName;
    private String pointTime;
    private double fare;
    private String status;

    public PointTimeItem() { this.status = "Active"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAreaId() { return areaId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public int getStopId() { return stopId; }
    public void setStopId(int stopId) { this.stopId = stopId; }

    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }

    public int getRouteId() { return routeId; }
    public void setRouteId(int routeId) { this.routeId = routeId; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getPointTime() { return pointTime; }
    public void setPointTime(String pointTime) { this.pointTime = pointTime; }

    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}