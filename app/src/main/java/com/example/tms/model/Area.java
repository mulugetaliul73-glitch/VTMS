package com.example.tms.model;

import java.io.Serializable;

public class Area implements Serializable {
    private int id;
    private String areaName;
    private String status;

    public Area(int id, String areaName, String status) {
        this.id = id;
        this.areaName = areaName;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
