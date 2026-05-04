package com.dac.drt.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình thuật toán DRT, đọc từ application.yaml prefix "drt.algorithm".
 */
@Configuration
@ConfigurationProperties(prefix = "drt.algorithm")
@Getter
@Setter
public class DrtAlgorithmProperties {

    /** Khoảng cách tối đa từ vị trí thực tới virtual stop (mét) */
    private int maxWalkingDistanceMeters = 100;

    /** Tốc độ trung bình của xe (km/h) */
    private int avgSpeedKmh = 30;

    /** Thời gian đi vòng tối đa cho phép khi chèn khách mới (phút) */
    private int maxDetourMinutes = 15;

    /** Sức chứa mặc định của xe */
    private int maxCapacityDefault = 6;
}
