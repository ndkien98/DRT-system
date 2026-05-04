package com.dac.drt.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "routes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    /**
     * Ordered sequence of stop IDs as JSON array.
     * Format: [{"stopId":1,"type":"PICKUP","bookingId":5}, ...]
     */
    @Column(name = "stop_sequence", columnDefinition = "TEXT")
    private String stopSequence;

    /**
     * ETA list per stop as JSON array.
     * Format: [{"stopId":1,"eta":"2026-05-04T10:30:00"}, ...]
     */
    @Column(name = "eta_list", columnDefinition = "TEXT")
    private String etaList;

    @Column(nullable = false)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
