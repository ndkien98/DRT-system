package com.dac.drt.config;

import com.dac.drt.domain.entity.*;
import com.dac.drt.domain.enums.VehicleStatus;
import com.dac.drt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Seed dữ liệu demo cho khu vực Hà Nội.
 * Chạy khi profile "dev" hoặc mặc định.
 * Tạo: 1 service area, 20 virtual stops, 3 vehicles, 5 passengers.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ServiceAreaRepository serviceAreaRepository;
    private final VirtualStopRepository virtualStopRepository;
    private final VehicleRepository vehicleRepository;
    private final PassengerRepository passengerRepository;

    private final GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);

    @Override
    public void run(String... args) {
        if (serviceAreaRepository.count() > 0) {
            log.info("Data already seeded, skipping.");
            return;
        }

        log.info("🌱 Seeding demo data for Hanoi...");

        // ===== 1. Service Area: Cầu Giấy - Thanh Xuân =====
        Coordinate[] boundary = new Coordinate[]{
                new Coordinate(105.770, 21.050),  // Tây Bắc
                new Coordinate(105.850, 21.050),  // Đông Bắc
                new Coordinate(105.850, 20.985),  // Đông Nam
                new Coordinate(105.770, 20.985),  // Tây Nam
                new Coordinate(105.770, 21.050)   // Đóng polygon
        };
        Polygon areaBoundary = gf.createPolygon(boundary);

        ServiceArea area = serviceAreaRepository.save(ServiceArea.builder()
                .name("Cầu Giấy - Thanh Xuân")
                .boundary(areaBoundary)
                .active(true)
                .build());

        // ===== 2. Virtual Stops (20 điểm trong khu vực) =====
        String[][] stops = {
                {"VS-01 Keangnam", "105.7833", "21.0175"},
                {"VS-02 Trần Duy Hưng", "105.7920", "21.0102"},
                {"VS-03 Nguyễn Chí Thanh", "105.8050", "21.0267"},
                {"VS-04 Cầu Giấy", "105.7920", "21.0320"},
                {"VS-05 Lê Văn Lương", "105.8010", "21.0010"},
                {"VS-06 Khuất Duy Tiến", "105.7980", "21.0030"},
                {"VS-07 Nguyễn Trãi", "105.8095", "20.9950"},
                {"VS-08 Đại học QG", "105.7820", "21.0380"},
                {"VS-09 Mỹ Đình", "105.7720", "21.0270"},
                {"VS-10 Phạm Hùng", "105.7800", "21.0220"},
                {"VS-11 Tố Hữu", "105.7900", "20.9970"},
                {"VS-12 Hoàng Đạo Thuý", "105.8000", "21.0080"},
                {"VS-13 Trung Hoà", "105.8020", "21.0120"},
                {"VS-14 Yên Hoà", "105.8010", "21.0200"},
                {"VS-15 Dịch Vọng", "105.7950", "21.0350"},
                {"VS-16 Nhổn", "105.7730", "21.0450"},
                {"VS-17 Thanh Xuân Trung", "105.8120", "20.9920"},
                {"VS-18 Hạ Đình", "105.8130", "20.9890"},
                {"VS-19 Láng Hạ", "105.8140", "21.0160"},
                {"VS-20 Giảng Võ", "105.8200", "21.0230"}
        };

        for (String[] s : stops) {
            virtualStopRepository.save(VirtualStop.builder()
                    .name(s[0])
                    .location(gf.createPoint(new Coordinate(Double.parseDouble(s[1]), Double.parseDouble(s[2]))))
                    .area(area)
                    .build());
        }

        // ===== 3. Vehicles (3 xe 7 chỗ) =====
        vehicleRepository.save(Vehicle.builder()
                .plateNumber("29A-12345")
                .capacity(6)
                .currentPassengers(0)
                .status(VehicleStatus.IDLE)
                .currentLocation(gf.createPoint(new Coordinate(105.7850, 21.0280)))
                .area(area)
                .build());

        vehicleRepository.save(Vehicle.builder()
                .plateNumber("29A-67890")
                .capacity(6)
                .currentPassengers(0)
                .status(VehicleStatus.IDLE)
                .currentLocation(gf.createPoint(new Coordinate(105.8020, 21.0050)))
                .area(area)
                .build());

        vehicleRepository.save(Vehicle.builder()
                .plateNumber("29A-11111")
                .capacity(6)
                .currentPassengers(0)
                .status(VehicleStatus.IDLE)
                .currentLocation(gf.createPoint(new Coordinate(105.7950, 21.0180)))
                .area(area)
                .build());

        // ===== 4. Passengers (5 khách test) =====
        passengerRepository.save(Passenger.builder().name("Nguyễn Văn A").phone("0901234561").email("a@test.vn").build());
        passengerRepository.save(Passenger.builder().name("Trần Thị B").phone("0901234562").email("b@test.vn").build());
        passengerRepository.save(Passenger.builder().name("Lê Văn C").phone("0901234563").email("c@test.vn").build());
        passengerRepository.save(Passenger.builder().name("Phạm Thị D").phone("0901234564").email("d@test.vn").build());
        passengerRepository.save(Passenger.builder().name("Hoàng Văn E").phone("0901234565").email("e@test.vn").build());

        log.info("✅ Seeded: 1 area, {} stops, 3 vehicles, 5 passengers", stops.length);
    }
}
