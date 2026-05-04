package com.dac.drt.algorithm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Thuật toán Nearest Insertion Heuristic cho bài toán DVRPTW.
 * Chèn cặp (pickup, dropoff) vào tuyến đường hiện tại sao cho
 * tổng khoảng cách tăng thêm là nhỏ nhất, đảm bảo ràng buộc:
 * - Pickup luôn trước Dropoff
 * - Capacity không vượt quá giới hạn
 */
@Component
@RequiredArgsConstructor
public class NearestInsertionSolver {

    private final HaversineCalculator haversine;

    /**
     * Một điểm dừng trong tuyến đường.
     */
    @Data
    @AllArgsConstructor
    public static class RouteStop {
        private long stopId;
        private double lat;
        private double lng;
        private String type; // "PICKUP" hoặc "DROPOFF"
        private long bookingId;
        private int passengerDelta; // +1 cho PICKUP, -1 cho DROPOFF
    }

    /**
     * Kết quả sau khi chèn — tuyến mới và chi phí tăng thêm.
     */
    @Data
    @AllArgsConstructor
    public static class InsertionResult {
        private List<RouteStop> newRoute;
        private double additionalCostKm;
        private boolean feasible;
    }

    /**
     * Chèn cặp pickup/dropoff vào tuyến hiện tại ở vị trí tối ưu.
     *
     * @param currentRoute Tuyến đường hiện tại (có thể rỗng)
     * @param pickup Điểm đón mới
     * @param dropoff Điểm trả mới
     * @param maxCapacity Sức chứa tối đa của xe
     * @param currentLoad Số khách hiện tại trên xe
     * @return InsertionResult với tuyến mới hoặc feasible=false nếu không thể chèn
     */
    public InsertionResult findBestInsertion(
            List<RouteStop> currentRoute,
            RouteStop pickup,
            RouteStop dropoff,
            int maxCapacity,
            int currentLoad
    ) {
        if (currentRoute.isEmpty()) {
            // Tuyến rỗng → chỉ cần thêm pickup rồi dropoff
            List<RouteStop> newRoute = new ArrayList<>();
            newRoute.add(pickup);
            newRoute.add(dropoff);
            double cost = haversine.distanceInKm(
                    pickup.getLat(), pickup.getLng(),
                    dropoff.getLat(), dropoff.getLng()
            );
            return new InsertionResult(newRoute, cost, true);
        }

        double bestCost = Double.MAX_VALUE;
        int bestPickupIdx = -1;
        int bestDropoffIdx = -1;

        int n = currentRoute.size();

        // Thử tất cả cặp vị trí (i, j) hợp lệ: 0 <= i <= n, i < j <= n+1
        for (int i = 0; i <= n; i++) {
            for (int j = i + 1; j <= n + 1; j++) {
                // Kiểm tra capacity constraint
                if (!checkCapacityFeasibility(currentRoute, i, j, maxCapacity, currentLoad)) {
                    continue;
                }

                // Tính chi phí chèn
                double cost = calculateInsertionCost(currentRoute, pickup, dropoff, i, j);
                if (cost < bestCost) {
                    bestCost = cost;
                    bestPickupIdx = i;
                    bestDropoffIdx = j;
                }
            }
        }

        if (bestPickupIdx == -1) {
            return new InsertionResult(currentRoute, 0, false);
        }

        // Tạo tuyến mới
        List<RouteStop> newRoute = new ArrayList<>(currentRoute);
        newRoute.add(bestPickupIdx, pickup);
        newRoute.add(bestDropoffIdx, dropoff);

        return new InsertionResult(newRoute, bestCost, true);
    }

    /**
     * Tính chi phí tăng thêm khi chèn pickup tại vị trí i và dropoff tại vị trí j.
     */
    private double calculateInsertionCost(
            List<RouteStop> route, RouteStop pickup, RouteStop dropoff, int i, int j
    ) {
        double cost = 0;

        // Chi phí chèn pickup tại vị trí i
        if (i == 0) {
            cost += haversine.distanceInKm(
                    pickup.getLat(), pickup.getLng(),
                    route.get(0).getLat(), route.get(0).getLng()
            );
        } else if (i == route.size()) {
            cost += haversine.distanceInKm(
                    route.get(i - 1).getLat(), route.get(i - 1).getLng(),
                    pickup.getLat(), pickup.getLng()
            );
        } else {
            RouteStop prev = route.get(i - 1);
            RouteStop next = route.get(i);
            double oldDist = haversine.distanceInKm(prev.getLat(), prev.getLng(), next.getLat(), next.getLng());
            double newDist = haversine.distanceInKm(prev.getLat(), prev.getLng(), pickup.getLat(), pickup.getLng())
                    + haversine.distanceInKm(pickup.getLat(), pickup.getLng(), next.getLat(), next.getLng());
            cost += newDist - oldDist;
        }

        // Chi phí chèn dropoff tại vị trí j (trong tuyến đã có pickup chèn vào)
        // Simplified: thêm khoảng cách tới dropoff
        if (j == i + 1) {
            // Dropoff ngay sau pickup
            cost += haversine.distanceInKm(pickup.getLat(), pickup.getLng(), dropoff.getLat(), dropoff.getLng());
        } else {
            // Dropoff ở vị trí khác
            int adjustedJ = j - 1; // vì pickup chưa thực sự chèn
            if (adjustedJ < route.size()) {
                RouteStop prev = (adjustedJ == i) ? pickup : route.get(adjustedJ - 1);
                RouteStop next = route.get(adjustedJ);
                cost += haversine.distanceInKm(prev.getLat(), prev.getLng(), dropoff.getLat(), dropoff.getLng())
                        + haversine.distanceInKm(dropoff.getLat(), dropoff.getLng(), next.getLat(), next.getLng())
                        - haversine.distanceInKm(prev.getLat(), prev.getLng(), next.getLat(), next.getLng());
            } else {
                RouteStop prev = route.get(route.size() - 1);
                cost += haversine.distanceInKm(prev.getLat(), prev.getLng(), dropoff.getLat(), dropoff.getLng());
            }
        }

        return cost;
    }

    /**
     * Kiểm tra ràng buộc capacity khi chèn pickup tại i và dropoff tại j.
     * Đảm bảo tại mọi điểm trên tuyến, số khách không vượt quá maxCapacity.
     */
    private boolean checkCapacityFeasibility(
            List<RouteStop> route, int pickupIdx, int dropoffIdx, int maxCapacity, int currentLoad
    ) {
        int load = currentLoad;
        int insertedPickup = 0;

        for (int k = 0; k <= route.size(); k++) {
            if (k == pickupIdx) {
                load += 1; // Pickup: thêm 1 khách
                insertedPickup = 1;
            }
            if (k == dropoffIdx) {
                load -= 1; // Dropoff: bớt 1 khách
            }
            if (load > maxCapacity) {
                return false;
            }
            if (k < route.size()) {
                load += route.get(k).getPassengerDelta();
                if (load > maxCapacity) {
                    return false;
                }
            }
        }
        return true;
    }
}
