package com.example.tms.model;

public class RouteItem {
    private int id;
    private String routeName;
    private String startLocation;
    private String endLocation;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getStartLocation() { return startLocation; }
    public void setStartLocation(String startLocation) { this.startLocation = startLocation; }

    public String getEndLocation() { return endLocation; }
    public void setEndLocation(String endLocation) { this.endLocation = endLocation; }

    @Override
    public String toString() {
        return routeName + " (" + startLocation + " -> " + endLocation + ")";
    }
}