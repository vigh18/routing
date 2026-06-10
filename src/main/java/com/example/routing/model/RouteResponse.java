package com.example.routing.model;

import java.util.List;

/**
 * Successful response payload: the ordered list of country cca3 codes
 * forming the land route, including origin and destination.
 */
public class RouteResponse {

    private final List<String> route;

    public RouteResponse(List<String> route) {
        this.route = route;
    }

    public List<String> getRoute() {
        return route;
    }
}
