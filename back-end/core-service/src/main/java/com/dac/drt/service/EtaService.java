package com.dac.drt.service;

import com.dac.drt.algorithm.HaversineCalculator;
import com.dac.drt.config.DrtAlgorithmProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Tính ETA (Estimated Time of Arrival) dựa trên khoảng cách
 * và tốc độ trung bình cấu hình.
 */
@Service
@RequiredArgsConstructor
public class EtaService {

    private final HaversineCalculator haversine;
    private final DrtAlgorithmProperties properties;

    /**
     * Tính ETA từ vị trí hiện tại tới điểm đích.
     */
    public LocalDateTime calculateEta(
            double fromLat, double fromLng,
            double toLat, double toLng
    ) {
        double minutes = haversine.estimatedTimeMinutes(
                fromLat, fromLng, toLat, toLng, properties.getAvgSpeedKmh()
        );
        // Thêm 2 phút buffer cho mỗi stop (đón/trả)
        long totalSeconds = (long) ((minutes + 2) * 60);
        return LocalDateTime.now().plusSeconds(totalSeconds);
    }

    /**
     * Tính ETA từ một thời điểm cho trước (dùng cho chuỗi stops).
     */
    public LocalDateTime calculateEtaFrom(
            LocalDateTime fromTime,
            double fromLat, double fromLng,
            double toLat, double toLng
    ) {
        double minutes = haversine.estimatedTimeMinutes(
                fromLat, fromLng, toLat, toLng, properties.getAvgSpeedKmh()
        );
        long totalSeconds = (long) ((minutes + 1) * 60);
        return fromTime.plusSeconds(totalSeconds);
    }
}
