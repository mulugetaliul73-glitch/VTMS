package com.example.tms.model;

public class Route {
    private String routeId;
    private String routeName;
    private String startLocation;
    private String endLocation;
    private double distanceKm;

    public Route() {}

    public Route(String routeId, String routeName, String startLocation, String endLocation, double distanceKm) {
        this.routeId = routeId;
        this.routeName = routeName;
        this.startLocation = startLocation;
        this.endLocation = endLocation;
        this.distanceKm = distanceKm;
    }

    public String getRouteId() { return routeId; }
    public String getRouteName() { return routeName; }
    public String getStartLocation() { return startLocation; }
    public String getEndLocation() { return endLocation; }
    public double getDistanceKm() { return distanceKm; }
}
