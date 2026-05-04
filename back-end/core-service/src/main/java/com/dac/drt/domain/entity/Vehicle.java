package com.dac.drt.domain.entity;

import com.dac.drt.domain.enums.VehicleStatus;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate_number", nullable = false, unique = true)
    private String plateNumber;

    @Column(nullable = false)
    @Builder.Default
    private Integer capacity = 6;

    @Column(name = "current_passengers")
    @Builder.Default
    private Integer currentPassengers = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VehicleStatus status = VehicleStatus.IDLE;

    /**
     * Vị trí hiện tại của xe (PostGIS POINT), cập nhật realtime từ GPS.
     */
    @Column(name = "current_location", columnDefinition = "geometry(Point, 4326)")
    private Point currentLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private ServiceArea area;
}
