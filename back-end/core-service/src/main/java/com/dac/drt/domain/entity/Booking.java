package com.dac.drt.domain.entity;

import com.dac.drt.domain.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    /** Toạ độ gốc mà hành khách nhập */
    @Column(name = "pickup_coord", columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point pickupCoord;

    @Column(name = "dropoff_coord", columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point dropoffCoord;

    /** Điểm dừng ảo được ánh xạ gần nhất */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_stop_id")
    private VirtualStop pickupStop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dropoff_stop_id")
    private VirtualStop dropoffStop;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "requested_at", nullable = false)
    @Builder.Default
    private LocalDateTime requestedAt = LocalDateTime.now();

    @Column(name = "eta_pickup")
    private LocalDateTime etaPickup;

    @Column(name = "eta_dropoff")
    private LocalDateTime etaDropoff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    /** Thứ tự trong route sequence (pickup order) */
    @Column(name = "route_order")
    private Integer routeOrder;
}
