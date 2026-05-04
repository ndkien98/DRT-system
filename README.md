# Demand Responsive Transit (DRT) System MVP

Hệ thống Giao thông công cộng theo nhu cầu (DRT) - Một giải pháp tối ưu hóa việc ghép xe (ride-pooling) và định tuyến động cho các vùng đô thị.

---

## 1. Các tính năng chính (Key Features)

*   **Đặt chuyến thông minh (Dynamic Booking):** Hành khách chọn điểm đón/trả tự do trên bản đồ, hệ thống tự động ánh xạ vào các điểm dừng ảo (Virtual Stops) gần nhất.
*   **Định tuyến động (Dynamic Routing):** Thuật toán tự động tính toán và chèn thêm các điểm dừng mới vào lộ trình hiện tại của xe bus mà không gây ảnh hưởng quá lớn đến các khách hàng đang có trên xe.
*   **Giám sát thời gian thực (Real-time Tracking):** Theo dõi vị trí xe và trạng thái di chuyển trực quan qua bản đồ dựa trên kết nối WebSocket.
*   **Dashboard điều hành (Operator Dashboard):** Tổng hợp các chỉ số vận hành (KPIs) như tỷ lệ lấp đầy xe, số lượng booking chờ xử lý, và trạng thái đội xe.
*   **Bản đồ Adapter (Map Provider Adapter):** Thiết kế linh hoạt cho phép chuyển đổi giữa OpenStreetMap (mặc định), Google Maps và Mapbox chỉ bằng một dòng cấu hình.

---

## 2. Kiến trúc & Công nghệ (Tech Stack)

### Kiến trúc hệ thống
Hệ thống được thiết kế theo mô hình Client-Server với sự hỗ trợ của cơ sở dữ liệu không gian (Spatial Database):
*   **Backend:** Kiến trúc phân lớp (Controller-Service-Repository) tích hợp Routing Engine.
*   **Frontend:** React SPA với kiến trúc Store-based state management (Zustand).
*   **Database:** PostgreSQL tích hợp PostGIS để xử lý các phép toán hình học (vùng dịch vụ, khoảng cách GPS).

### Công nghệ & Thư viện sử dụng
*   **Backend:** 
    *   Spring Boot 3.4.5 (Java 21)
    *   Hibernate Spatial / PostGIS: Xử lý dữ liệu không gian.
    *   JGraphT: Thư viện xử lý đồ thị.
    *   Spring WebSocket (STOMP): Truyền tin realtime.
    *   MapStruct / Lombok: Tối ưu hóa code.
*   **Frontend:**
    *   React 19 + Vite (TypeScript)
    *   Leaflet (react-leaflet): Hiển thị bản đồ và Marker.
    *   Zustand: Quản lý trạng thái ứng dụng.
    *   Axios: Giao tiếp API.
    *   Lucide React: Hệ thống biểu tượng giao diện.

---

## 3. Thuật toán định tuyến (Routing Algorithm)

Hệ thống sử dụng thuật toán Nearest Insertion Heuristic để giải bài toán DVRPTW (Dynamic Vehicle Routing Problem with Time Windows):

1.  **Virtual Stop Mapping:** Khi nhận tọa độ GPS từ khách, hệ thống dùng PostGIS (ST_DWithin) để tìm điểm dừng ảo gần nhất trong bán kính cho phép.
2.  **Vehicle Selection:** Lọc các xe đang hoạt động trong cùng vùng dịch vụ và còn chỗ trống.
3.  **Cost-based Insertion:**
    *   Thuật toán thử chèn điểm đón (Pickup) và điểm trả (Dropoff) vào tất cả các vị trí có thể có trong lộ trình hiện tại của xe.
    *   Tính toán Chi phí (Distance/Time increase).
    *   Chỉ chấp nhận các phương án chèn không vi phạm ràng buộc về thời gian vòng vo (Max Detour) và sức chứa của xe (Capacity).
4.  **ETA Calculation:** Tính toán thời gian dự kiến đón/trả dựa trên khoảng cách Haversine và vận tốc trung bình của vùng.

---

## 4. Hướng dẫn cài đặt môi trường

### 4.1. Cài đặt Java (JDK 21)
Backend sử dụng Java 21.
1.  Tải JDK 21 tại: [Adoptium (Temurin 21)](https://adoptium.net/temurin/releases/?version=21).
2.  Chạy file cài đặt (.msi hoặc .exe trên Windows).
3.  **Kiểm tra:** Mở Terminal/CMD và gõ: `java -version`.

### 4.2. Cài đặt Node.js & NPM
Frontend sử dụng React + Vite.
1.  Tải Node.js bản LTS tại: [nodejs.org](https://nodejs.org/).
2.  Chạy file cài đặt.
3.  **Kiểm tra:** Mở Terminal/CMD và gõ: `node -v` và `npm -v`.

### 4.3. Cài đặt PostgreSQL & PostGIS
1.  Tải PostgreSQL v16 tại: [postgresql.org](https://www.postgresql.org/download/windows/).
2.  **Cài đặt PostGIS:** Sau khi cài xong Postgres, chạy Stack Builder -> Chọn Spatial Extensions -> Chọn PostGIS v3.4 Bundle.

---

## 5. Thiết lập Database (Manual)

Mở pgAdmin hoặc SQL Shell (psql) và thực hiện:

```sql
-- 1. Tạo User
CREATE USER drt_user WITH PASSWORD 'drt_pass';

-- 2. Tạo Database
CREATE DATABASE drt_db OWNER drt_user;

-- 3. Kích hoạt PostGIS (Chạy lệnh này sau khi đã kết nối vào drt_db)
CREATE EXTENSION IF NOT EXISTS postgis;
```

---

## 6. Cách chạy Project

### Chạy Backend (Spring Boot)
```bash
cd "back-end/core-service"
.\mvnw.cmd spring-boot:run
```

### Chạy Frontend (React)
```bash
cd "font-end/web-app/web-app"
npm install
npm run dev
```

Truy cập: http://localhost:3000
