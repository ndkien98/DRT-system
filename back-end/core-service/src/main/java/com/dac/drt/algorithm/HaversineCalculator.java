package com.dac.drt.algorithm;

import org.springframework.stereotype.Component;

/**
 * Tính khoảng cách giữa 2 toạ độ GPS bằng công thức Haversine.
 * Trả về khoảng cách tính bằng mét.
 */
@Component
public class HaversineCalculator {

    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    /**
     * Tính khoảng cách giữa 2 điểm trên bề mặt Trái Đất.
     *
     * @param lat1 Vĩ độ điểm 1 (degrees)
     * @param lng1 Kinh độ điểm 1 (degrees)
     * @param lat2 Vĩ độ điểm 2 (degrees)
     * @param lng2 Kinh độ điểm 2 (degrees)
     * @return Khoảng cách tính bằng mét
     */
    public double distanceInMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }

    /**
     * Tính khoảng cách tính bằng km.
     */
    public double distanceInKm(double lat1, double lng1, double lat2, double lng2) {
        return distanceInMeters(lat1, lng1, lat2, lng2) / 1000.0;
    }

    /**
     * Ước tính thời gian di chuyển (phút) với tốc độ trung bình.
     */
    public double estimatedTimeMinutes(double lat1, double lng1, double lat2, double lng2, double avgSpeedKmh) {
        double distanceKm = distanceInKm(lat1, lng1, lat2, lng2);
        return (distanceKm / avgSpeedKmh) * 60.0;
    }
}
