package com.example.tms.model;

import java.io.Serializable;

public class RouteAssignment implements Serializable {
    private int id;
    private String vehicle;
    private String driver;
    private String staff;
    private String route;
    private String date;

    public RouteAssignment(int id, String vehicle, String driver, String staff, String route, String date) {
        this.id = id;
        this.vehicle = vehicle;
        this.driver = driver;
        this.staff = staff;
        this.route = route;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }

    public String getDriver() { return driver; }
    public void setDriver(String driver) { this.driver = driver; }

    public String getStaff() { return staff; }
    public void setStaff(String staff) { this.staff = staff; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
