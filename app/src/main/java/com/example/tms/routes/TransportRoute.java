package com.example.tms.routes;

import java.io.Serializable;

public class TransportRoute implements Serializable {
    private final String id;
    private final String routeName;
    private final String startLocation;
    private final String endLocation;

    public TransportRoute(String id, String routeName, String startLocation, String endLocation) {
        this.id = id;
        this.routeName = routeName;
        this.startLocation = startLocation;
        this.endLocation = endLocation;
    }

    public String getId() {
        return id;
    }

    public String getRouteName() {
        return routeName;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return routeName.toLowerCase().contains(q)
                || startLocation.toLowerCase().contains(q)
                || endLocation.toLowerCase().contains(q);
    }
}
