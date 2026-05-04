import { useEffect, useState } from 'react';
import { Bus, MapPin, Clock, TrendingUp, Users, CheckCircle } from 'lucide-react';
import { areaApi } from '../api/areaApi';
import { useBookingStore } from '../store/useBookingStore';
import { useVehicleStore } from '../store/useVehicleStore';
import type { DashboardStats as DashboardStatsType } from '../types';
import { VEHICLE_STATUS_COLORS, STATUS_COLORS } from '../utils/constants';
import dayjs from 'dayjs';

export default function OperatorDashboard() {
  const [stats, setStats] = useState<DashboardStatsType | null>(null);
  const { bookings, fetchBookings } = useBookingStore();
  const { vehicles, fetchVehicles } = useVehicleStore();

  useEffect(() => {
    areaApi.getDashboardStats().then(setStats).catch(() => {});
    fetchBookings();
    fetchVehicles();

    const interval = setInterval(() => {
      areaApi.getDashboardStats().then(setStats).catch(() => {});
      fetchBookings();
      fetchVehicles();
    }, 10000);
    return () => clearInterval(interval);
  }, []);

  return (
    <>
      <div className="header">
        <h1 className="header-title">📊 Dashboard Điều Hành</h1>
        <div className="header-actions">
          <span style={{ fontSize: 13, color: 'var(--text-muted)' }}>
            Cập nhật: {dayjs().format('HH:mm:ss')}
          </span>
        </div>
      </div>

      <div className="page-content">
        {/* Stats Cards */}
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--accent)' }}>
              {stats?.totalBookings ?? '-'}
            </div>
            <div className="stat-label">Tổng Bookings</div>
            <div className="stat-icon">📋</div>
          </div>
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--warning)' }}>
              {stats?.pendingBookings ?? '-'}
            </div>
            <div className="stat-label">Đang chờ</div>
            <div className="stat-icon">⏳</div>
          </div>
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--info)' }}>
              {stats?.activeBookings ?? '-'}
            </div>
            <div className="stat-label">Đang hoạt động</div>
            <div className="stat-icon">🚌</div>
          </div>
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--success)' }}>
              {stats?.completedBookings ?? '-'}
            </div>
            <div className="stat-label">Hoàn thành</div>
            <div className="stat-icon">✅</div>
          </div>
          <div className="stat-card">
            <div className="stat-value">{stats?.totalVehicles ?? '-'}</div>
            <div className="stat-label">Tổng xe</div>
            <div className="stat-icon">🚐</div>
          </div>
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--success)' }}>
              {stats?.idleVehicles ?? '-'}
            </div>
            <div className="stat-label">Xe rảnh</div>
            <div className="stat-icon">🟢</div>
          </div>
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--info)' }}>
              {stats?.enRouteVehicles ?? '-'}
            </div>
            <div className="stat-label">Xe đang chạy</div>
            <div className="stat-icon">🔵</div>
          </div>
          <div className="stat-card">
            <div className="stat-value" style={{ color: 'var(--accent)' }}>
              {stats?.avgCapacityUtilization ?? '-'}%
            </div>
            <div className="stat-label">Tỷ lệ lấp đầy TB</div>
            <div className="stat-icon">📊</div>
          </div>
        </div>

        <div className="dashboard-grid">
          {/* Vehicles Table */}
          <div className="card">
            <div className="card-header">
              <span className="card-title">🚐 Danh sách xe</span>
            </div>
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Biển số</th>
                    <th>Trạng thái</th>
                    <th>Khách</th>
                    <th>Vị trí</th>
                  </tr>
                </thead>
                <tbody>
                  {vehicles.map((v) => (
                    <tr key={v.id}>
                      <td style={{ fontWeight: 600 }}>{v.plateNumber}</td>
                      <td>
                        <span className={`badge badge-${v.status.toLowerCase().replace('_', '-')}`}>
                          {v.status}
                        </span>
                      </td>
                      <td>{v.currentPassengers}/{v.capacity}</td>
                      <td style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                        {v.lat && v.lng ? `${v.lat.toFixed(4)}, ${v.lng.toFixed(4)}` : '-'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          {/* Bookings Table */}
          <div className="card">
            <div className="card-header">
              <span className="card-title">📋 Bookings gần đây</span>
            </div>
            <div className="table-container" style={{ maxHeight: 400, overflowY: 'auto' }}>
              <table>
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Khách</th>
                    <th>Trạng thái</th>
                    <th>Xe</th>
                    <th>ETA Đón</th>
                  </tr>
                </thead>
                <tbody>
                  {bookings.slice(0, 20).map((b) => (
                    <tr key={b.id}>
                      <td style={{ fontWeight: 600 }}>#{b.id}</td>
                      <td>{b.passengerName}</td>
                      <td>
                        <span className={`badge badge-${b.status.toLowerCase().replace('_', '-')}`}>
                          {b.status}
                        </span>
                      </td>
                      <td>{b.vehiclePlate || '-'}</td>
                      <td style={{ fontSize: 12 }}>
                        {b.etaPickup ? dayjs(b.etaPickup).format('HH:mm') : '-'}
                      </td>
                    </tr>
                  ))}
                  {bookings.length === 0 && (
                    <tr><td colSpan={5} style={{ textAlign: 'center', color: 'var(--text-muted)' }}>Chưa có booking</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
