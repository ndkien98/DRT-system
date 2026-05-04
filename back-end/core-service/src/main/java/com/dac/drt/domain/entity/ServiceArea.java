package com.dac.drt.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Polygon;

@Entity
@Table(name = "service_areas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /**
     * Ranh giới vùng dịch vụ (PostGIS POLYGON).
     * Dùng để kiểm tra điểm đón/trả có nằm trong vùng hay không.
     */
    @Column(columnDefinition = "geometry(Polygon, 4326)")
    private Polygon boundary;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
