package com.hrportal.util;

/**
 * Utility class for calculating geographical distance
 * between two GPS coordinates using the Haversine formula.
 */
public class GeoLocationUtil {

    private static final double EARTH_RADIUS_IN_METERS = 6371000.0;

    private GeoLocationUtil() {
        // Prevent object creation for this utility class.
    }

    /**
     * Calculates the distance between employee and office coordinates.
     *
     * @return distance in meters
     */
    public static double calculateDistance(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2) {

        double lat1 = Math.toRadians(latitude1);
        double lat2 = Math.toRadians(latitude2);

        double latitudeDifference = Math.toRadians(latitude2 - latitude1);
        double longitudeDifference = Math.toRadians(longitude2 - longitude1);

        double a = Math.sin(latitudeDifference / 2)
                * Math.sin(latitudeDifference / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(longitudeDifference / 2)
                * Math.sin(longitudeDifference / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_IN_METERS * c;
    }
}