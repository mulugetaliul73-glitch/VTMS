package com.example.tms.model;

import java.io.Serializable;

public class TransportStop implements Serializable {
    private int id;
    private String stopName;
    private String route;
    private int sequence;
    private String location;
    private String area;
    private String status;

    public TransportStop(int id, String stopName, String route, int sequence,
                         String location, String area, String status) {
        this.id = id;
        this.stopName = stopName;
        this.route = route;
        this.sequence = sequence;
        this.location = location;
        this.area = area;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public int getSequence() { return sequence; }
    public void setSequence(int sequence) { this.sequence = sequence; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
