package com.example.aitravelplanner.model;

import java.util.List;

public class RouteData {
    private List<RoutePath> paths;

    public RouteData(List<RoutePath> paths) {
        this.paths = paths;
    }

    public List<RoutePath> getPaths() {
        return paths;
    }

    public void setPaths(List<RoutePath> paths) {
        this.paths = paths;
    }

    public static class RoutePath {
        private String mode; // 步行、公交、驾车
        private double distance;
        private int duration;
        private List<LatLng> waypoints;

        public RoutePath(String mode, double distance, int duration, List<LatLng> waypoints) {
            this.mode = mode;
            this.distance = distance;
            this.duration = duration;
            this.waypoints = waypoints;
        }

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public int getDuration() {
            return duration;
        }

        public void setDuration(int duration) {
            this.duration = duration;
        }

        public List<LatLng> getWaypoints() {
            return waypoints;
        }

        public void setWaypoints(List<LatLng> waypoints) {
            this.waypoints = waypoints;
        }
    }

    public static class LatLng {
        private double latitude;
        private double longitude;

        public LatLng(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public double getLatitude() {
            return latitude;
        }

        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
    }
}