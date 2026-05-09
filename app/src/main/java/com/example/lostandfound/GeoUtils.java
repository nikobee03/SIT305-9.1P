package com.example.lostandfound;

/**
 * Utility class for geo-related calculations.
 * Currently used to calculate the distance between two latitude/longitude points.
 */
public class GeoUtils {

    /**
     * Calculates the distance in kilometres between two points on Earth
     * using the Haversine formula.
     *
     * @param lat1 latitude of the first point
     * @param lon1 longitude of the first point
     * @param lat2 latitude of the second point
     * @param lon2 longitude of the second point
     * @return distance between the two points in kilometres
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        // Average radius of the Earth in kilometres
        double earthRadiusKm = 6371.0;

        // Difference in latitude and longitude, converted to radians
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        // Haversine formula:
        // a = sin²(Δlat/2) + cos(lat1) * cos(lat2) * sin²(Δlon/2)
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        // c = 2 * atan2(√a, √(1-a))
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Final distance = Earth radius * angular distance
        return earthRadiusKm * c;
    }
}