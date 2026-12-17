package com.example.tms.model;

public class AreaItem {
    private int id;
    private String areaName;
    private String status;

    public AreaItem() { this.status = "Active"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() { return areaName; }
}